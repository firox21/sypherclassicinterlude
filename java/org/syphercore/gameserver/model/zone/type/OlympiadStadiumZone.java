package org.syphercore.gameserver.model.zone.type;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.enums.PlayerCondOverride;
import org.syphercore.gameserver.enums.TeleportWhereType;
import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.Spawn;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.model.actor.instance.Door;
import org.syphercore.gameserver.model.olympiad.OlympiadGameTask;
import org.syphercore.gameserver.model.zone.AbstractZoneSettings;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.model.zone.ZoneRespawn;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ExOlympiadMatchEnd;

/**
 * An olympiad stadium
 */
public class OlympiadStadiumZone extends ZoneRespawn
{
	private final List<Door> _doors = new ArrayList<>(2);
	private final List<Spawn> _buffers = new ArrayList<>(2);
	private final List<Location> _spectatorLocations = new ArrayList<>(1);
	
	public OlympiadStadiumZone(int id)
	{
		super(id);
		AbstractZoneSettings settings = ZoneManager.getSettings(getName());
		if (settings == null)
		{
			settings = new Settings();
		}
		setSettings(settings);
	}
	
	public class Settings extends AbstractZoneSettings
	{
		private OlympiadGameTask _task = null;
		
		protected Settings()
		{
		}
		
		public OlympiadGameTask getOlympiadTask()
		{
			return _task;
		}
		
		protected void setTask(OlympiadGameTask task)
		{
			_task = task;
		}
		
		@Override
		public void clear()
		{
			_task = null;
		}
	}
	
	@Override
	public Settings getSettings()
	{
		return (Settings) super.getSettings();
	}
	
	@Override
	public void parseLoc(int x, int y, int z, String type)
	{
		if ((type != null) && type.equals("spectatorSpawn"))
		{
			_spectatorLocations.add(new Location(x, y, z));
		}
		else
		{
			super.parseLoc(x, y, z, type);
		}
	}
	
	public void registerTask(OlympiadGameTask task)
	{
		getSettings().setTask(task);
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
		creature.setInsideZone(ZoneId.PVP, true);
		
		if (creature.isPlayer() && (getSettings().getOlympiadTask() != null) && getSettings().getOlympiadTask().isBattleStarted())
		{
			creature.sendPacket(SystemMessageId.YOU_HAVE_ENTERED_A_COMBAT_ZONE);
			getSettings().getOlympiadTask().getGame().sendOlympiadInfo(creature);
		}
		
		if (creature.isPlayable())
		{
			final Player player = creature.asPlayer();
			if (player != null)
			{
				// Only participants, observers and GMs allowed.
				if (!player.canOverrideCond(PlayerCondOverride.ZONE_CONDITIONS) && !player.isInOlympiadMode() && !player.inObserverMode())
				{
					ThreadPool.execute(new KickPlayer(player));
				}
				else
				{
					// Check for pet.
					final Summon pet = player.getPet();
					if (pet != null)
					{
						pet.unSummon(player);
					}
				}
			}
		}
	}
	
	@Override
	protected void onExit(Creature creature)
	{
		creature.setInsideZone(ZoneId.PVP, false);
		
		if (creature.isPlayer() && (getSettings().getOlympiadTask() != null) && getSettings().getOlympiadTask().isBattleStarted())
		{
			creature.sendPacket(SystemMessageId.YOU_HAVE_LEFT_A_COMBAT_ZONE);
			creature.sendPacket(ExOlympiadMatchEnd.STATIC_PACKET);
		}
	}
	
	private static class KickPlayer implements Runnable
	{
		private Player _player;
		
		protected KickPlayer(Player player)
		{
			_player = player;
		}
		
		@Override
		public void run()
		{
			if (_player != null)
			{
				_player.getServitors().values().forEach(s -> s.unSummon(_player));
				_player.teleToLocation(TeleportWhereType.TOWN, null);
				_player = null;
			}
		}
	}
	
	public List<Door> getDoors()
	{
		return _doors;
	}
	
	public List<Spawn> getBuffers()
	{
		return _buffers;
	}
	
	public List<Location> getSpectatorSpawns()
	{
		return _spectatorLocations;
	}
}
