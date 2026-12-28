package org.syphercore.gameserver.data.sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.enums.PrivateStoreType;
import org.syphercore.gameserver.model.ManufactureItem;
import org.syphercore.gameserver.model.TradeItem;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.SellBuffHolder;
import org.syphercore.gameserver.network.Disconnection;
import org.syphercore.gameserver.network.serverpackets.LeaveWorld;
import org.syphercore.gameserver.util.OfflineTradeUtil;

public class OfflineTraderTable
{
	private static final Logger LOGGER = Logger.getLogger(OfflineTraderTable.class.getName());
	
	// SQL DEFINITIONS
	private static final String SAVE_OFFLINE_STATUS = "INSERT INTO character_offline_trade (`charId`,`time`,`type`,`title`) VALUES (?,?,?,?)";
	private static final String SAVE_ITEMS = "INSERT INTO character_offline_trade_items (`charId`,`item`,`count`,`price`) VALUES (?,?,?,?)";
	private static final String CLEAR_OFFLINE_TABLE = "DELETE FROM character_offline_trade";
	private static final String CLEAR_OFFLINE_TABLE_PLAYER = "DELETE FROM character_offline_trade WHERE `charId`=?";
	private static final String CLEAR_OFFLINE_TABLE_ITEMS = "DELETE FROM character_offline_trade_items";
	private static final String CLEAR_OFFLINE_TABLE_ITEMS_PLAYER = "DELETE FROM character_offline_trade_items WHERE `charId`=?";
	private static final String LOAD_OFFLINE_STATUS = "SELECT * FROM character_offline_trade";
	private static final String LOAD_OFFLINE_ITEMS = "SELECT * FROM character_offline_trade_items WHERE `charId`=?";
	
	private final Set<Integer> _activeTraders = ConcurrentHashMap.newKeySet();
	private final ConcurrentHashMap<Integer, ScheduledFuture<?>> _expirationTasks = new ConcurrentHashMap<>();
	private static boolean _expirationTaskStarted = false;
	
	protected OfflineTraderTable()
	{
	}
	
	private void ensureExpirationTask()
	{
		if (_expirationTaskStarted || (getMaxDurationMillis() <= 0))
		{
			return;
		}
		
		if (Config.OFFLINE_TRADE_ENABLE || Config.OFFLINE_CRAFT_ENABLE)
		{
			_expirationTaskStarted = true;
			final long intervalMs = getCheckIntervalMillis();
			ThreadPool.scheduleAtFixedRate(new ExpirationCheckTask(), intervalMs, intervalMs);
		}
	}
	
	public static long getCheckIntervalMillis()
	{
		return Config.OFFLINE_EXPIRATION_CHECK_INTERVAL_MINUTES * 60_000L;
	}
	
	public int[] getActiveTraderIds()
	{
		return _activeTraders.stream().mapToInt(Integer::intValue).toArray();
	}
	
	public void registerOfflineTrader(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		_activeTraders.add(player.getObjectId());
		scheduleExpiration(player);
	}
	
	private void cancelExpiration(int objectId)
	{
		final ScheduledFuture<?> task = _expirationTasks.remove(objectId);
		if (task != null)
		{
			task.cancel(false);
		}
	}
	
	public void storeOffliners()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement stm1 = con.prepareStatement(CLEAR_OFFLINE_TABLE);
			PreparedStatement stm2 = con.prepareStatement(CLEAR_OFFLINE_TABLE_ITEMS);
			PreparedStatement stm3 = con.prepareStatement(SAVE_OFFLINE_STATUS);
			PreparedStatement stmItems = con.prepareStatement(SAVE_ITEMS))
		{
			stm1.execute();
			stm2.execute();
			con.setAutoCommit(false); // avoid halfway done
			for (Player pc : World.getInstance().getPlayers())
			{
				try
				{
					if (pc.isInStoreMode() && ((pc.getClient() == null) || pc.getClient().isDetached()))
					{
						stm3.setInt(1, pc.getObjectId()); // Char Id
						stm3.setLong(2, pc.getOfflineStartTime());
						stm3.setInt(3, pc.isSellingBuffs() ? PrivateStoreType.SELL_BUFFS.getId() : pc.getPrivateStoreType().getId()); // store type
						String title = null;
						
						switch (pc.getPrivateStoreType())
						{
							case BUY:
							{
								if (!Config.OFFLINE_TRADE_ENABLE)
								{
									continue;
								}
								title = pc.getBuyList().getTitle();
								for (TradeItem i : pc.getBuyList().getItems())
								{
									stmItems.setInt(1, pc.getObjectId());
									stmItems.setInt(2, i.getItem().getId());
									stmItems.setLong(3, i.getCount());
									stmItems.setLong(4, i.getPrice());
									stmItems.executeUpdate();
									stmItems.clearParameters();
								}
								break;
							}
							case SELL:
							case PACKAGE_SELL:
							{
								if (!Config.OFFLINE_TRADE_ENABLE)
								{
									continue;
								}
								title = pc.getSellList().getTitle();
								if (pc.isSellingBuffs())
								{
									for (SellBuffHolder holder : pc.getSellingBuffs())
									{
										stmItems.setInt(1, pc.getObjectId());
										stmItems.setInt(2, holder.getSkillId());
										stmItems.setLong(3, 0);
										stmItems.setLong(4, holder.getPrice());
										stmItems.executeUpdate();
										stmItems.clearParameters();
									}
								}
								else
								{
									for (TradeItem i : pc.getSellList().getItems())
									{
										stmItems.setInt(1, pc.getObjectId());
										stmItems.setInt(2, i.getObjectId());
										stmItems.setLong(3, i.getCount());
										stmItems.setLong(4, i.getPrice());
										stmItems.executeUpdate();
										stmItems.clearParameters();
									}
								}
								break;
							}
							case MANUFACTURE:
							{
								if (!Config.OFFLINE_CRAFT_ENABLE)
								{
									continue;
								}
								title = pc.getStoreName();
								for (ManufactureItem i : pc.getManufactureItems().values())
								{
									stmItems.setInt(1, pc.getObjectId());
									stmItems.setInt(2, i.getRecipeId());
									stmItems.setLong(3, 0);
									stmItems.setLong(4, i.getCost());
									stmItems.executeUpdate();
									stmItems.clearParameters();
								}
								break;
							}
						}
						stm3.setString(4, title);
						stm3.executeUpdate();
						stm3.clearParameters();
						// No need to call con.commit() as HikariCP autocommit is true.
					}
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error while saving offline trader: " + pc.getObjectId() + " " + e, e);
				}
			}
			LOGGER.info(getClass().getSimpleName() + ": Offline traders stored.");
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error while saving offline traders: " + e, e);
		}
	}
	
	public void restoreOfflineTraders()
	{
		LOGGER.info(getClass().getSimpleName() + ": Loading offline traders...");
		int nTraders = 0;
		try (Connection con = DatabaseFactory.getConnection();
			Statement stm = con.createStatement();
			ResultSet rs = stm.executeQuery(LOAD_OFFLINE_STATUS))
		{
			while (rs.next())
			{
				final int charId = rs.getInt("charId");
				final long time = rs.getLong("time");
				if (isExpired(time))
				{
					deleteExpiredTraderRecord(con, charId);
					continue;
				}
				
				final int typeId = rs.getInt("type");
				boolean isSellBuff = false;
				if (typeId == PrivateStoreType.SELL_BUFFS.getId())
				{
					isSellBuff = true;
				}
				
				final PrivateStoreType type = isSellBuff ? PrivateStoreType.PACKAGE_SELL : PrivateStoreType.findById(typeId);
				if (type == null)
				{
					LOGGER.warning(getClass().getSimpleName() + ": PrivateStoreType with id " + rs.getInt("type") + " could not be found.");
					continue;
				}
				
				if (type == PrivateStoreType.NONE)
				{
					continue;
				}
				
				Player player = null;
				
				try
				{
					player = Player.load(rs.getInt("charId"));
					player.setOnlineStatus(true, false);
					player.setOfflineStartTime(time);
					
					if (isSellBuff)
					{
						player.setSellingBuffs(true);
					}
					
					player.spawnMe(player.getX(), player.getY(), player.getZ());
					try (PreparedStatement stmItems = con.prepareStatement(LOAD_OFFLINE_ITEMS))
					{
						stmItems.setInt(1, player.getObjectId());
						try (ResultSet items = stmItems.executeQuery())
						{
							switch (type)
							{
								case BUY:
								{
									while (items.next())
									{
										if (player.getBuyList().addItemByItemId(items.getInt(2), items.getLong(3), items.getLong(4)) == null)
										{
											continue;
											// throw new NullPointerException();
										}
									}
									player.getBuyList().setTitle(rs.getString("title"));
									break;
								}
								case SELL:
								case PACKAGE_SELL:
								{
									if (player.isSellingBuffs())
									{
										while (items.next())
										{
											player.getSellingBuffs().add(new SellBuffHolder(items.getInt("item"), items.getLong("price")));
										}
									}
									else
									{
										while (items.next())
										{
											if (player.getSellList().addItem(items.getInt(2), items.getLong(3), items.getLong(4)) == null)
											{
												continue;
												// throw new NullPointerException();
											}
										}
									}
									player.getSellList().setTitle(rs.getString("title"));
									player.getSellList().setPackaged(type == PrivateStoreType.PACKAGE_SELL);
									break;
								}
								case MANUFACTURE:
								{
									while (items.next())
									{
										player.getManufactureItems().put(items.getInt(2), new ManufactureItem(items.getInt(2), items.getLong(4)));
									}
									player.setStoreName(rs.getString("title"));
									break;
								}
							}
						}
					}
					player.sitDown();
					if (Config.OFFLINE_SET_NAME_COLOR)
					{
						player.getAppearance().setNameColor(Config.OFFLINE_NAME_COLOR);
					}
					player.setPrivateStoreType(type);
					player.setOnlineStatus(true, true);
					player.restoreEffects();
					if (!Config.OFFLINE_ABNORMAL_EFFECTS.isEmpty())
					{
						player.getEffectList().startAbnormalVisualEffect(Config.OFFLINE_ABNORMAL_EFFECTS.get(Rnd.get(Config.OFFLINE_ABNORMAL_EFFECTS.size())));
					}
					player.broadcastUserInfo();
					if (!OfflineTradeUtil.isValidOfflineTradeLocation(player))
					{
						deleteExpiredTraderRecord(con, player.getObjectId());
						Disconnection.of(player).defaultSequence(LeaveWorld.STATIC_PACKET);
						continue;
					}
					registerOfflineTrader(player);
					nTraders++;
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error loading trader: " + player, e);
					if (player != null)
					{
						deleteExpiredTraderRecord(con, player.getObjectId());
						Disconnection.of(player).defaultSequence(LeaveWorld.STATIC_PACKET);
					}
				}
			}
			
			World.OFFLINE_TRADE_COUNT = nTraders;
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + nTraders + " offline traders.");
			ensureExpirationTask();
			
			if (!Config.STORE_OFFLINE_TRADE_IN_REALTIME)
			{
				try (Statement stm1 = con.createStatement())
				{
					stm1.execute(CLEAR_OFFLINE_TABLE);
					stm1.execute(CLEAR_OFFLINE_TABLE_ITEMS);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error while loading offline traders: ", e);
		}
	}
	
	public synchronized void onTransaction(Player trader, boolean finished, boolean firstCall)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement stm1 = con.prepareStatement(CLEAR_OFFLINE_TABLE_ITEMS_PLAYER);
			PreparedStatement stm2 = con.prepareStatement(CLEAR_OFFLINE_TABLE_PLAYER);
			PreparedStatement stm3 = con.prepareStatement(SAVE_ITEMS);
			PreparedStatement stm4 = con.prepareStatement(SAVE_OFFLINE_STATUS))
		{
			String title = null;
			stm1.setInt(1, trader.getObjectId()); // Char Id
			stm1.execute();
			
			// Trade is done - clear info
			if (finished)
			{
				stm2.setInt(1, trader.getObjectId()); // Char Id
				stm2.execute();
			}
			else
			{
				try
				{
					if (OfflineTradeUtil.isOfflineTrader(trader))
					{
						boolean hasItems = false;
						switch (trader.getPrivateStoreType())
						{
							case BUY:
							{
								if (firstCall)
								{
									title = trader.getBuyList().getTitle();
								}
								for (TradeItem i : trader.getBuyList().getItems())
								{
									stm3.setInt(1, trader.getObjectId());
									stm3.setInt(2, i.getItem().getId());
									stm3.setLong(3, i.getCount());
									stm3.setLong(4, i.getPrice());
									stm3.addBatch();
									hasItems = true;
								}
								break;
							}
							case SELL:
							case PACKAGE_SELL:
							{
								if (firstCall)
								{
									title = trader.getSellList().getTitle();
								}
								if (trader.isSellingBuffs())
								{
									for (SellBuffHolder holder : trader.getSellingBuffs())
									{
										stm3.setInt(1, trader.getObjectId());
										stm3.setInt(2, holder.getSkillId());
										stm3.setLong(3, 0);
										stm3.setLong(4, holder.getPrice());
										stm3.addBatch();
										hasItems = true;
									}
								}
								else
								{
									for (TradeItem i : trader.getSellList().getItems())
									{
										stm3.setInt(1, trader.getObjectId());
										stm3.setInt(2, i.getObjectId());
										stm3.setLong(3, i.getCount());
										stm3.setLong(4, i.getPrice());
										stm3.addBatch();
										hasItems = true;
									}
								}
								break;
							}
							case MANUFACTURE:
							{
								if (firstCall)
								{
									title = trader.getStoreName();
								}
								for (ManufactureItem i : trader.getManufactureItems().values())
								{
									stm3.setInt(1, trader.getObjectId());
									stm3.setInt(2, i.getRecipeId());
									stm3.setLong(3, 0);
									stm3.setLong(4, i.getCost());
									stm3.addBatch();
									hasItems = true;
								}
								break;
							}
						}
						if (hasItems)
						{
							stm3.executeBatch();
						}
						if (firstCall)
						{
							stm4.setInt(1, trader.getObjectId());
							stm4.setLong(2, trader.getOfflineStartTime());
							stm4.setInt(3, trader.isSellingBuffs() ? PrivateStoreType.SELL_BUFFS.getId() : trader.getPrivateStoreType().getId());
							stm4.setString(4, title);
							stm4.executeUpdate();
						}
					}
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error while saving offline trader: " + trader.getObjectId() + " " + e, e);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error while saving offline traders: " + e, e);
		}
	}
	
	public static long getMaxDurationMillis()
	{
		if (Config.OFFLINE_MAX_HOURS > 0)
		{
			return Config.OFFLINE_MAX_HOURS * 3600_000L;
		}
		
		if (Config.OFFLINE_MAX_DAYS > 0)
		{
			return Config.OFFLINE_MAX_DAYS * 24L * 3600_000L;
		}
		
		return 0L;
	}
	
	public static boolean isExpired(long offlineStartTime)
	{
		final long maxDuration = getMaxDurationMillis();
		return (maxDuration > 0) && (offlineStartTime > 0) && ((System.currentTimeMillis() - offlineStartTime) >= maxDuration);
	}
	
	public void scheduleExpiration(Player player)
	{
		final long maxDuration = getMaxDurationMillis();
		if ((player == null) || (maxDuration <= 0))
		{
			return;
		}
		
		final long startTime = player.getOfflineStartTime();
		if (startTime <= 0)
		{
			return;
		}
		
		final int objectId = player.getObjectId();
		cancelExpiration(objectId);
		
		final long remaining = (startTime + maxDuration) - System.currentTimeMillis();
		if (remaining <= 0)
		{
			kickExpiredTrader(player);
			return;
		}
		
		final ScheduledFuture<?> task = ThreadPool.schedule(() ->
		{
			_expirationTasks.remove(objectId);
			final Player trader = World.getInstance().getPlayer(objectId);
			if ((trader != null) && OfflineTradeUtil.isOfflineTrader(trader) && isExpired(trader.getOfflineStartTime()))
			{
				kickExpiredTrader(trader);
			}
		}, remaining);
		
		if (task != null)
		{
			_expirationTasks.put(objectId, task);
		}
	}
	
	public void kickExpiredTrader(Player player)
	{
		if ((player == null) || !OfflineTradeUtil.isOfflineTrader(player))
		{
			return;
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Offline shop expired for " + player);
		kickOfflineTrader(player);
	}
	
	public void kickOfflineTrader(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		player.setOfflineStartTime(0);
		if (Config.OFFLINE_DISCONNECT_FINISHED)
		{
			player.setPrivateStoreType(PrivateStoreType.NONE);
		}
		else
		{
			removeTrader(player.getObjectId());
			Disconnection.of(player).defaultSequence(LeaveWorld.STATIC_PACKET);
		}
	}
	
	private void deleteExpiredTraderRecord(Connection con, int charId) throws Exception
	{
		try (PreparedStatement stm1 = con.prepareStatement(CLEAR_OFFLINE_TABLE_ITEMS_PLAYER);
			PreparedStatement stm2 = con.prepareStatement(CLEAR_OFFLINE_TABLE_PLAYER))
		{
			stm1.setInt(1, charId);
			stm1.execute();
			stm2.setInt(1, charId);
			stm2.execute();
		}
	}
	
	public synchronized void removeTrader(int traderObjId)
	{
		cancelExpiration(traderObjId);
		_activeTraders.remove(traderObjId);
		if (World.OFFLINE_TRADE_COUNT > 0)
		{
			World.OFFLINE_TRADE_COUNT--;
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement stm1 = con.prepareStatement(CLEAR_OFFLINE_TABLE_ITEMS_PLAYER);
			PreparedStatement stm2 = con.prepareStatement(CLEAR_OFFLINE_TABLE_PLAYER))
		{
			stm1.setInt(1, traderObjId);
			stm1.execute();
			
			stm2.setInt(1, traderObjId);
			stm2.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Error while removing offline trader: " + traderObjId + " " + e, e);
		}
	}
	
	/**
	 * Gets the single instance of OfflineTradersTable.
	 * @return single instance of OfflineTradersTable
	 */
	public static OfflineTraderTable getInstance()
	{
		final OfflineTraderTable instance = SingletonHolder.INSTANCE;
		instance.ensureExpirationTask();
		return instance;
	}
	
	private class ExpirationCheckTask implements Runnable
	{
		private static final int MAX_CHECKS_PER_RUN = 50;
		private boolean _working;
		private int _cursor;
		
		@Override
		public void run()
		{
			if (_working || (getMaxDurationMillis() <= 0))
			{
				return;
			}
			
			final int[] traderIds = getActiveTraderIds();
			if (traderIds.length == 0)
			{
				_cursor = 0;
				return;
			}
			
			_working = true;
			try
			{
				int processed = 0;
				int index = _cursor;
				while ((processed < MAX_CHECKS_PER_RUN) && (processed < traderIds.length))
				{
					if (index >= traderIds.length)
					{
						index = 0;
					}
					
					final int objectId = traderIds[index++];
					processed++;
					
					final Player player = World.getInstance().getPlayer(objectId);
					if (player == null)
					{
						removeTrader(objectId);
						continue;
					}
					
					if (!OfflineTradeUtil.isOfflineTrader(player) || !OfflineTradeUtil.isValidOfflineTradeLocation(player))
					{
						kickOfflineTrader(player);
						continue;
					}
					
					if (isExpired(player.getOfflineStartTime()))
					{
						kickExpiredTrader(player);
					}
				}
				_cursor = index;
			}
			finally
			{
				_working = false;
			}
		}
	}
	
	private static class SingletonHolder
	{
		protected static final OfflineTraderTable INSTANCE = new OfflineTraderTable();
	}
}
