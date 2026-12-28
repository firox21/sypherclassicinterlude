package org.syphercore.gameserver.util;

import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.data.sql.OfflineTraderTable;
import org.syphercore.gameserver.instancemanager.AntiFeedManager;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.model.olympiad.OlympiadManager;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.serverpackets.ServerClose;

public class OfflineTradeUtil
{
	protected static final Logger LOGGER_ACCOUNTING = Logger.getLogger("accounting");
	
	private OfflineTradeUtil()
	{
	}
	
	public static boolean isValidOfflineTradeLocation(Player player)
	{
		if (player == null)
		{
			return false;
		}
		
		if (player.isInOlympiadMode() || player.isRegisteredOnEvent() || player.isJailed())
		{
			return false;
		}
		
		if ((player.getVehicle() != null) || (player.getInstanceWorld() != null))
		{
			return false;
		}
		
		if (player.isInsideZone(ZoneId.NO_STORE))
		{
			return false;
		}
		
		if (Config.OFFLINE_MODE_IN_PEACE_ZONE && !player.isInsideZone(ZoneId.PEACE))
		{
			return false;
		}
		
		return true;
	}
	
	public static boolean isOfflineTrader(Player player)
	{
		if ((player == null) || player.isOfflinePlay() || (player.getOfflineStartTime() <= 0) || !player.isInStoreMode())
		{
			return false;
		}
		
		final GameClient client = player.getClient();
		if (client != null)
		{
			return client.isDetached();
		}
		
		return true;
	}
	
	private static boolean offlineMode(Player player)
	{
		if ((player == null) || !isValidOfflineTradeLocation(player) || !player.canLogout())
		{
			return false;
		}
		
		if (OfflineTraderTable.isExpired(player.getOfflineStartTime()))
		{
			return false;
		}
		
		boolean canSetShop = false;
		switch (player.getPrivateStoreType())
		{
			case SELL:
			case PACKAGE_SELL:
			case BUY:
			case MANUFACTURE:
			{
				canSetShop = Config.OFFLINE_TRADE_ENABLE;
				break;
			}
			default:
			{
				canSetShop = Config.OFFLINE_CRAFT_ENABLE && player.isCrafting();
				break;
			}
		}
		
		final GameClient client = player.getClient();
		if ((client == null) || client.isDetached())
		{
			return false;
		}
		
		return canSetShop;
	}
	
	public static boolean enteredOfflineMode(Player player)
	{
		if (!offlineMode(player))
		{
			return false;
		}
		
		World.OFFLINE_TRADE_COUNT++;
		
		final GameClient client = player.getClient();
		client.close(ServerClose.STATIC_PACKET);
		if (!Config.DUALBOX_COUNT_OFFLINE_TRADERS)
		{
			AntiFeedManager.getInstance().onDisconnect(client);
		}
		client.setDetached(true);
		
		player.leaveParty();
		OlympiadManager.getInstance().unRegisterNoble(player);
		
		Summon pet = player.getPet();
		if (pet != null)
		{
			pet.setRestoreSummon(true);
			pet.unSummon(player);
			pet = player.getPet();
			if (pet != null)
			{
				pet.broadcastNpcInfo(0);
			}
		}
		
		player.getServitors().values().forEach(s ->
		{
			s.setRestoreSummon(true);
			s.unSummon(player);
		});
		
		if (Config.OFFLINE_SET_NAME_COLOR)
		{
			player.getAppearance().setNameColor(Config.OFFLINE_NAME_COLOR);
			player.broadcastUserInfo();
		}
		
		player.setOfflineStartTime(System.currentTimeMillis());
		
		if (Config.STORE_OFFLINE_TRADE_IN_REALTIME)
		{
			OfflineTraderTable.getInstance().onTransaction(player, false, true);
		}
		
		player.storeMe();
		LOGGER_ACCOUNTING.info("Entering offline mode, " + client);
		
		if (!Config.OFFLINE_ABNORMAL_EFFECTS.isEmpty())
		{
			player.getEffectList().startAbnormalVisualEffect(Config.OFFLINE_ABNORMAL_EFFECTS.get(Rnd.get(Config.OFFLINE_ABNORMAL_EFFECTS.size())));
		}
		
		OfflineTraderTable.getInstance().registerOfflineTrader(player);
		return true;
	}
}
