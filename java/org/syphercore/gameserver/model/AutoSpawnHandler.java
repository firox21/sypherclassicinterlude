package org.syphercore.gameserver.model;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.commons.util.IXmlReader;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.data.SpawnTable;
import org.syphercore.gameserver.instancemanager.IdManager;
import org.syphercore.gameserver.instancemanager.MapRegionManager;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.events.AbstractScript;
import org.syphercore.gameserver.model.interfaces.IIdentifiable;
import org.syphercore.gameserver.model.sevensigns.SevenSigns;
import org.syphercore.gameserver.util.Broadcast;

/**
 * Auto Spawn handler.<br>
 * Allows spawning of a NPC object based on a timer.<br>
 * (From the official idea used for the Merchant and Blacksmith of Mammon)<br>
 * General Usage: - Call registerSpawn() with the parameters listed below.<br>
 * int npcId int[][] spawnPoints or specify NULL to add points later.<br>
 * int initialDelay (If < 0 = default value) int respawnDelay (If < 0 = default value)<br>
 * int despawnDelay (If < 0 = default value or if = 0, function disabled)<br>
 * spawnPoints is a standard two-dimensional int array containing X,Y and Z coordinates.<br>
 * The default respawn/despawn delays are currently every hour (as for Mammon on official servers).<br>
 * The resulting AutoSpawnInstance object represents the newly added spawn index.<br>
 * The internal methods of this object can be used to adjust random spawning, for instance a call to setRandomSpawn(1, true); would set the spawn at index 1 to be randomly rather than sequentially-based.<br>
 * Also they can be used to specify the number of NPC instances to spawn using setSpawnCount(), and broadcast a message to all users using setBroadcast().<br>
 * Random Spawning = OFF by default Broadcasting = OFF by default
 */
public class AutoSpawnHandler
{
	protected static final Logger LOGGER = Logger.getLogger(AutoSpawnHandler.class.getName());
	
	private static final int MAMMON_MERCHANT_NPC_ID = 31113;
	private static final int MAMMON_BLACKSMITH_NPC_ID = 31126;
	
	private static final int DEFAULT_INITIAL_SPAWN = 30000; // 30 seconds after registration
	private static final int DEFAULT_RESPAWN = 3600000; // 1 hour in millisecs
	private static final int DEFAULT_DESPAWN = 3600000; // 1 hour in millisecs
	
	protected Map<Integer, AutoSpawnInstance> _registeredSpawns = new ConcurrentHashMap<>();
	protected Map<Integer, ScheduledFuture<?>> _runningSpawns = new ConcurrentHashMap<>();
	
	protected boolean _activeState = true;
	
	private static boolean mammonMerchantOrBlacksmith(int npcId)
	{
		return (npcId == MAMMON_MERCHANT_NPC_ID) || (npcId == MAMMON_BLACKSMITH_NPC_ID);
	}
	
	protected AutoSpawnHandler()
	{
		restoreSpawnData();
	}
	
	public int size()
	{
		return _registeredSpawns.size();
	}
	
	public void reload()
	{
		// unload
		unload();
		
		// create clean list
		_registeredSpawns.clear();
		_runningSpawns.clear();
		
		// load
		restoreSpawnData();
		loadMammonGiranSpawnXml();
	}
	
	public void unload()
	{
		// stop all timers
		for (ScheduledFuture<?> sf : _runningSpawns.values())
		{
			if (sf != null)
			{
				sf.cancel(true);
			}
		}
		// unregister all registered spawns
		for (AutoSpawnInstance asi : _registeredSpawns.values())
		{
			if (asi != null)
			{
				removeSpawn(asi);
			}
		}
	}
	
	private void restoreSpawnData()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * FROM random_spawn ORDER BY groupId ASC");
			PreparedStatement ps = con.prepareStatement("SELECT * FROM random_spawn_loc WHERE groupId=?"))
		{
			// Restore spawn group data, then the location data.
			while (rs.next())
			{
				final int npcId = rs.getInt("npcId");
				if (mammonMerchantOrBlacksmith(npcId))
				{
					continue;
				}
				// Register random spawn group, set various options on the created spawn instance.
				final AutoSpawnInstance spawnInst = registerSpawn(npcId, rs.getInt("initialDelay"), rs.getInt("respawnDelay"), rs.getInt("despawnDelay"));
				spawnInst.setSpawnCount(rs.getInt("count"));
				spawnInst.setBroadcast(Boolean.parseBoolean(rs.getString("broadcastSpawn")));
				spawnInst.setRandomSpawn(Boolean.parseBoolean(rs.getString("randomSpawn")));
				
				// Restore the spawn locations for this spawn group/instance.
				ps.setInt(1, rs.getInt("groupId"));
				try (ResultSet rs2 = ps.executeQuery())
				{
					ps.clearParameters();
					while (rs2.next())
					{
						// Add each location to the spawn group/instance.
						spawnInst.addSpawnLocation(rs2.getInt("x"), rs2.getInt("y"), rs2.getInt("z"), rs2.getInt("heading"));
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "AutoSpawnHandler: Could not restore spawn data: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Registers a spawn with the given parameters with the spawner, and marks it as active.<br>
	 * Returns a AutoSpawnInstance containing info about the spawn.
	 * @param npcId
	 * @param spawnPoints
	 * @param initialDelay (If < 0 = default value)
	 * @param respawnDelay (If < 0 = default value)
	 * @param despawnDelay (If < 0 = default value or if = 0, function disabled)
	 * @return AutoSpawnInstance spawnInst
	 */
	public AutoSpawnInstance registerSpawn(int npcId, int[][] spawnPoints, int initialDelay, int respawnDelay, int despawnDelay)
	{
		final AutoSpawnInstance newSpawn = new AutoSpawnInstance(npcId, initialDelay < 0 ? DEFAULT_INITIAL_SPAWN : initialDelay, respawnDelay < 0 ? DEFAULT_RESPAWN : respawnDelay, despawnDelay < 0 ? DEFAULT_DESPAWN : despawnDelay);
		if (spawnPoints != null)
		{
			for (int[] spawnPoint : spawnPoints)
			{
				newSpawn.addSpawnLocation(spawnPoint);
			}
		}
		
		final int newId = IdManager.getInstance().getNextId();
		newSpawn._objectId = newId;
		_registeredSpawns.put(newId, newSpawn);
		
		setSpawnActive(newSpawn, true);
		return newSpawn;
	}
	
	/**
	 * Registers a spawn with the given parameters with the spawner, and marks it as active.<br>
	 * Returns a AutoSpawnInstance containing info about the spawn.<br>
	 * <b>Warning:</b> Spawn locations must be specified separately using addSpawnLocation().
	 * @param npcId
	 * @param initialDelay (If < 0 = default value)
	 * @param respawnDelay (If < 0 = default value)
	 * @param despawnDelay (If < 0 = default value or if = 0, function disabled)
	 * @return AutoSpawnInstance spawnInst
	 */
	public AutoSpawnInstance registerSpawn(int npcId, int initialDelay, int respawnDelay, int despawnDelay)
	{
		return registerSpawn(npcId, null, initialDelay, respawnDelay, despawnDelay);
	}
	
	/**
	 * Remove a registered spawn from the list, specified by the given spawn instance.
	 * @param spawnInst
	 * @return boolean removedSuccessfully
	 */
	public boolean removeSpawn(AutoSpawnInstance spawnInst)
	{
		if (!isSpawnRegistered(spawnInst))
		{
			return false;
		}
		
		try
		{
			// Try to remove from the list of registered spawns if it exists.
			_registeredSpawns.remove(spawnInst.getId());
			
			// Cancel the currently associated running scheduled task.
			_runningSpawns.remove(spawnInst._objectId).cancel(false);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "AutoSpawnHandler: Could not auto spawn for NPC ID " + spawnInst._npcId + " (Object ID = " + spawnInst._objectId + "): " + e.getMessage(), e);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Remove a registered spawn from the list, specified by the given spawn object ID.
	 * @param objectId
	 */
	public void removeSpawn(int objectId)
	{
		removeSpawn(_registeredSpawns.get(objectId));
	}
	
	/**
	 * Sets the active state of the specified spawn.
	 * @param spawnInst
	 * @param isActive
	 */
	public void setSpawnActive(AutoSpawnInstance spawnInst, boolean isActive)
	{
		if (spawnInst == null)
		{
			return;
		}
		
		final int objectId = spawnInst._objectId;
		if (!isSpawnRegistered(objectId))
		{
			return;
		}
		
		ScheduledFuture<?> spawnTask = null;
		if (isActive)
		{
			final AutoSpawner rs = new AutoSpawner(objectId);
			spawnTask = spawnInst._desDelay > 0 ? ThreadPool.scheduleAtFixedRate(rs, spawnInst._initDelay, spawnInst._resDelay) : ThreadPool.schedule(rs, spawnInst._initDelay);
			_runningSpawns.put(objectId, spawnTask);
		}
		else
		{
			final AutoDespawner rd = new AutoDespawner(objectId);
			spawnTask = _runningSpawns.remove(objectId);
			if (spawnTask != null)
			{
				spawnTask.cancel(false);
			}
			ThreadPool.schedule(rd, 0);
		}
		spawnInst.setSpawnActive(isActive);
	}
	
	/**
	 * Sets the active state of all auto spawn instances to that specified, and cancels the scheduled spawn task if necessary.
	 * @param isActive
	 */
	public void setAllActive(boolean isActive)
	{
		if (_activeState == isActive)
		{
			return;
		}
		
		for (AutoSpawnInstance spawnInst : _registeredSpawns.values())
		{
			setSpawnActive(spawnInst, isActive);
		}
		
		_activeState = isActive;
	}
	
	/**
	 * Returns the number of milliseconds until the next occurrence of the given spawn.
	 * @param spawnInst
	 * @return
	 */
	public long getTimeToNextSpawn(AutoSpawnInstance spawnInst)
	{
		final int objectId = spawnInst.getObjectId();
		return !isSpawnRegistered(objectId) ? -1 : _runningSpawns.containsKey(objectId) ? _runningSpawns.get(objectId).getDelay(TimeUnit.MILLISECONDS) : 0;
	}
	
	/**
	 * Attempts to return the AutoSpawnInstance associated with the given NPC or Object ID type.<br>
	 * Note: If isObjectId == false, returns first instance for the specified NPC ID.
	 * @param id
	 * @param isObjectId
	 * @return AutoSpawnInstance spawnInst
	 */
	public AutoSpawnInstance getAutoSpawnInstance(int id, boolean isObjectId)
	{
		if (isObjectId)
		{
			if (isSpawnRegistered(id))
			{
				return _registeredSpawns.get(id);
			}
		}
		else
		{
			for (AutoSpawnInstance spawnInst : _registeredSpawns.values())
			{
				if (spawnInst.getId() == id)
				{
					return spawnInst;
				}
			}
		}
		return null;
	}
	
	public List<AutoSpawnInstance> getAutoSpawnInstances(int npcId)
	{
		final List<AutoSpawnInstance> result = new LinkedList<>();
		for (AutoSpawnInstance spawnInst : _registeredSpawns.values())
		{
			if (spawnInst.getId() == npcId)
			{
				result.add(spawnInst);
			}
		}
		return result;
	}
	
	/**
	 * Tests if the specified object ID is assigned to an auto spawn.
	 * @param objectId
	 * @return isAssigned
	 */
	public boolean isSpawnRegistered(int objectId)
	{
		return _registeredSpawns.containsKey(objectId);
	}
	
	/**
	 * Tests if the specified spawn instance is assigned to an auto spawn.
	 * @param spawnInst
	 * @return boolean isAssigned
	 */
	public boolean isSpawnRegistered(AutoSpawnInstance spawnInst)
	{
		return _registeredSpawns.containsValue(spawnInst);
	}
	
	/**
	 * AutoSpawner class<br>
	 * This handles the main spawn task for an auto spawn instance, and initializes a despawner if required.
	 */
	private class AutoSpawner implements Runnable
	{
		private final int _objectId;
		
		protected AutoSpawner(int objectId)
		{
			_objectId = objectId;
		}
		
		@Override
		public void run()
		{
			try
			{
				// Retrieve the required spawn instance for this spawn task.
				final AutoSpawnInstance spawnInst = _registeredSpawns.get(_objectId);
				
				// If the spawn is not scheduled to be active, cancel the spawn task.
				if (!spawnInst.isSpawnActive())
				{
					return;
				}
				
				final List<Location> locationList = spawnInst.getLocationList();
				
				// If there are no set co-ordinates, cancel the spawn task.
				if (locationList.isEmpty())
				{
					LOGGER.info("AutoSpawnHandler: No location co-ords specified for spawn instance (Object ID = " + _objectId + ").");
					return;
				}
				
				final int locationCount = locationList.size();
				int locationIndex = Rnd.get(locationCount);
				
				// If random spawning is disabled, the spawn at the next set of co-ordinates after the last.
				// If the index is greater than the number of possible spawns, reset the counter to zero.
				if (!spawnInst.isRandomSpawn())
				{
					locationIndex = spawnInst._lastLocIndex + 1;
					if (locationIndex == locationCount)
					{
						locationIndex = 0;
					}
					
					spawnInst._lastLocIndex = locationIndex;
				}
				
				// Set the X, Y and Z co-ordinates, where this spawn will take place.
				final int x = locationList.get(locationIndex).getX();
				final int y = locationList.get(locationIndex).getY();
				final int z = locationList.get(locationIndex).getZ();
				final int heading = locationList.get(locationIndex).getHeading();
				final Spawn newSpawn = new Spawn(spawnInst.getId());
				newSpawn.setXYZ(x, y, z);
				if (heading != -1)
				{
					newSpawn.setHeading(heading);
				}
				newSpawn.setAmount(spawnInst.getSpawnCount());
				if (spawnInst._desDelay == 0)
				{
					newSpawn.setRespawnDelay(spawnInst._resDelay);
				}
				
				// Add the new spawn information to the spawn table, but do not store it.
				SpawnTable.getInstance().addNewSpawn(newSpawn, false);
				Npc npcInst = null;
				if (spawnInst._spawnCount == 1)
				{
					npcInst = newSpawn.doSpawn();
					npcInst.setXYZ(npcInst.getX(), npcInst.getY(), npcInst.getZ());
					spawnInst.addNpc(npcInst);
				}
				else
				{
					for (int i = 0; i < spawnInst._spawnCount; i++)
					{
						npcInst = newSpawn.doSpawn();
						
						// To prevent spawning of more than one NPC in the exact same spot, move it slightly by a small random offset.
						npcInst.setXYZ(npcInst.getX() + Rnd.get(50), npcInst.getY() + Rnd.get(50), npcInst.getZ());
						
						// Add the NPC instance to the list of managed instances.
						spawnInst.addNpc(npcInst);
					}
				}
				newSpawn.stopRespawn();
				
				if (npcInst != null)
				{
					if (spawnInst.isRandomSpawn())
					{
						while (!World.getInstance().getVisibleObjectsInRange(npcInst, Npc.class, 5).isEmpty())
						{
							// LOGGER.log(Level.INFO, "AutoSpawnHandler: Random spawn location " + npcInst.getLocation() + " for " + npcInst + " is occupied. Teleporting...");
							npcInst.teleToLocation(locationList.get(Rnd.get(locationList.size())));
						}
					}
					
					if (spawnInst.isBroadcasting() && !mammonMerchantOrBlacksmith(npcInst.getId()))
					{
						Broadcast.toAllOnlinePlayers("The " + npcInst.getName() + " has spawned near " + MapRegionManager.getInstance().getClosestTownName(npcInst) + "!");
					}
				}
				
				// If there is no despawn time, do not create a despawn task.
				if (spawnInst.getDespawnDelay() > 0)
				{
					ThreadPool.schedule(new AutoDespawner(_objectId), spawnInst.getDespawnDelay() - 1000);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "AutoSpawnHandler: An error occurred while initializing spawn instance (Object ID = " + _objectId + "): " + e.getMessage(), e);
			}
		}
	}
	
	/**
	 * AutoDespawner Class<br>
	 * Simply used as a secondary class for despawning an auto spawn instance.
	 */
	private class AutoDespawner implements Runnable
	{
		private final int _objectId;
		
		protected AutoDespawner(int objectId)
		{
			_objectId = objectId;
		}
		
		@Override
		public void run()
		{
			try
			{
				final AutoSpawnInstance spawnInst = _registeredSpawns.get(_objectId);
				if (spawnInst == null)
				{
					LOGGER.info("AutoSpawnHandler: No spawn registered for object ID = " + _objectId + ".");
					return;
				}
				
				for (Npc npcInst : spawnInst.getNpcList())
				{
					if (npcInst == null)
					{
						continue;
					}
					
					if (spawnInst.isBroadcasting() && !mammonMerchantOrBlacksmith(npcInst.getId()))
					{
						Broadcast.toAllOnlinePlayers("The " + npcInst.getName() + " has departed from near " + MapRegionManager.getInstance().getClosestTownName(npcInst) + "!");
					}
					
					npcInst.deleteMe();
					SpawnTable.getInstance().deleteSpawn(npcInst.getSpawn(), false);
					spawnInst.removeNpc(npcInst);
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "AutoSpawnHandler: An error occurred while despawning spawn (Object ID = " + _objectId + "): " + e.getMessage(), e);
			}
		}
	}
	
	/**
	 * AutoSpawnInstance Class<br>
	 * Stores information about a registered auto spawn.
	 */
	public static class AutoSpawnInstance implements IIdentifiable
	{
		protected int _objectId;
		
		protected int _spawnIndex;
		
		protected int _npcId;
		
		protected int _initDelay;
		
		protected int _resDelay;
		
		protected int _desDelay;
		
		protected int _spawnCount = 1;
		
		protected int _lastLocIndex = -1;
		
		private final Queue<Npc> _npcList = new ConcurrentLinkedQueue<>();
		
		private final List<Location> _locList = new CopyOnWriteArrayList<>();
		
		private boolean _spawnActive;
		
		private boolean _randomSpawn = false;
		
		private boolean _broadcastAnnouncement = false;
		
		protected AutoSpawnInstance(int npcId, int initDelay, int respawnDelay, int despawnDelay)
		{
			_npcId = npcId;
			_initDelay = initDelay;
			_resDelay = respawnDelay;
			_desDelay = despawnDelay;
		}
		
		protected void setSpawnActive(boolean activeValue)
		{
			_spawnActive = activeValue;
		}
		
		protected boolean addNpc(Npc npcInst)
		{
			return _npcList.add(npcInst);
		}
		
		protected boolean removeNpc(Npc npcInst)
		{
			return _npcList.remove(npcInst);
		}
		
		public int getObjectId()
		{
			return _objectId;
		}
		
		public int getInitialDelay()
		{
			return _initDelay;
		}
		
		public int getRespawnDelay()
		{
			return _resDelay;
		}
		
		public int getDespawnDelay()
		{
			return _desDelay;
		}
		
		/**
		 * Gets the NPC ID.
		 * @return the NPC ID
		 */
		@Override
		public int getId()
		{
			return _npcId;
		}
		
		public int getSpawnCount()
		{
			return _spawnCount;
		}
		
		public List<Location> getLocationList()
		{
			return _locList;
		}
		
		public Queue<Npc> getNpcList()
		{
			return _npcList;
		}
		
		public List<Spawn> getSpawns()
		{
			final List<Spawn> npcSpawns = new ArrayList<>();
			for (Npc npcInst : _npcList)
			{
				npcSpawns.add(npcInst.getSpawn());
			}
			return npcSpawns;
		}
		
		public void setSpawnCount(int spawnCount)
		{
			_spawnCount = spawnCount;
		}
		
		public void setRandomSpawn(boolean randValue)
		{
			_randomSpawn = randValue;
		}
		
		public void setBroadcast(boolean broadcastValue)
		{
			_broadcastAnnouncement = broadcastValue;
		}
		
		public boolean isSpawnActive()
		{
			return _spawnActive;
		}
		
		public boolean isRandomSpawn()
		{
			return _randomSpawn;
		}
		
		public boolean isBroadcasting()
		{
			return _broadcastAnnouncement;
		}
		
		public boolean addSpawnLocation(int x, int y, int z, int heading)
		{
			return _locList.add(new Location(x, y, z, heading));
		}
		
		public boolean addSpawnLocation(int[] spawnLoc)
		{
			return (spawnLoc.length == 3) && addSpawnLocation(spawnLoc[0], spawnLoc[1], spawnLoc[2], -1);
		}
		
		public Location removeSpawnLocation(int locIndex)
		{
			try
			{
				return _locList.remove(locIndex);
			}
			catch (IndexOutOfBoundsException e)
			{
				return null;
			}
		}
	}
	
	private static final MammonGiranLocationLoader MAMMON_GIRAN_LOCATIONS = new MammonGiranLocationLoader();
	
	public static void loadMammonGiranSpawnXml()
	{
		MAMMON_GIRAN_LOCATIONS.load();
	}
	
	public static void syncMammonGiran(int npcId, AtomicReference<Npc> holder)
	{
		if (mammonGiranShouldSpawn())
		{
			final Npc cur = holder.get();
			if ((cur != null) && !cur.isAlikeDead() && !cur.isDecayed())
			{
				return;
			}
			if (cur != null)
			{
				cur.deleteMe();
				holder.set(null);
			}
			final Location loc = MAMMON_GIRAN_LOCATIONS.getRandomLocation(npcId);
			if (loc == null)
			{
				return;
			}
			final Npc spawned = AbstractScript.addSpawn(npcId, loc, false, 0);
			if (spawned != null)
			{
				holder.set(spawned);
				if (Config.ANNOUNCE_MAMMON_SPAWN)
				{
					Broadcast.toAllOnlinePlayers("The " + spawned.getName() + " has spawned near " + MapRegionManager.getInstance().getClosestTownName(spawned) + "!");
				}
			}
		}
		else
		{
			final Npc cur = holder.get();
			if (cur == null)
			{
				return;
			}
			if (Config.ANNOUNCE_MAMMON_SPAWN)
			{
				Broadcast.toAllOnlinePlayers("The " + cur.getName() + " has departed from near " + MapRegionManager.getInstance().getClosestTownName(cur) + "!");
			}
			cur.deleteMe();
			holder.set(null);
		}
	}
	
	private static boolean mammonGiranShouldSpawn()
	{
		return SevenSigns.getInstance().isRewardPeriod();
	}
	
	private static final class MammonGiranLocationLoader implements IXmlReader
	{
		private final Map<Integer, List<Location>> _locationsByNpcId = new HashMap<>();
		
		@Override
		public void load()
		{
			_locationsByNpcId.clear();
			parseDatapackFile("data/xml/MammonGiranSpawns.xml");
		}
		
		@Override
		public void parseDocument(Document doc, File f)
		{
			forEach(doc, "list", listNode -> forEach(listNode, "spawn", spawnNode ->
			{
				final StatSet spawnAttrs = new StatSet(parseAttributes(spawnNode));
				final int npcId = spawnAttrs.getInt("npcId");
				final List<Location> locs = new ArrayList<>();
				forEach(spawnNode, "loc", locNode ->
				{
					final StatSet loc = new StatSet(parseAttributes(locNode));
					locs.add(new Location(loc.getInt("x"), loc.getInt("y"), loc.getInt("z"), loc.getInt("heading", 0)));
				});
				if (locs.isEmpty())
				{
					LOGGER.warning(AutoSpawnHandler.class.getSimpleName() + ": npcId " + npcId + " empty loc in " + f.getName());
				}
				else
				{
					_locationsByNpcId.put(npcId, Collections.unmodifiableList(locs));
				}
			}));
		}
		
		Location getRandomLocation(int npcId)
		{
			final List<Location> list = _locationsByNpcId.get(npcId);
			if ((list == null) || list.isEmpty())
			{
				return null;
			}
			return list.get(Rnd.get(list.size()));
		}
	}
	
	public static AutoSpawnHandler getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final AutoSpawnHandler INSTANCE = new AutoSpawnHandler();
	}
}
