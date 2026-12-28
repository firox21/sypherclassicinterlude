package org.syphercore.gameserver.network.clientpackets.sayune;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.SayuneData;
import org.syphercore.gameserver.enums.CategoryType;
import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.SayuneEntry;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.SayuneRequest;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.model.zone.type.SayuneZone;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;

public class RequestFlyMoveStart extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || !player.isInsideZone(ZoneId.SAYUNE) || player.hasRequest(SayuneRequest.class) || (!player.isInCategory(CategoryType.SIXTH_CLASS_GROUP) && !Config.FREE_JUMPS_FOR_ALL))
		{
			return;
		}
		
		if (player.hasSummon())
		{
			player.sendPacket(SystemMessageId.YOU_MAY_NOT_USE_SAYUNE_WHILE_A_SERVITOR_IS_AROUND);
			return;
		}
		
		if (player.getReputation() < 0)
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_SAYUNE_WHILE_IN_A_CHAOTIC_STATE);
			return;
		}
		
		if (player.hasRequests())
		{
			player.sendPacket(SystemMessageId.SAYUNE_CANNOT_BE_USED_WHILE_TAKING_OTHER_ACTIONS);
			return;
		}
		
		final SayuneZone zone = ZoneManager.getInstance().getZone(player, SayuneZone.class);
		if (zone.getMapId() == -1)
		{
			player.sendMessage("That zone is not supported yet!");
			PacketLogger.warning(getClass().getSimpleName() + ": " + player + " Requested sayune on zone with no map id set");
			return;
		}
		
		final SayuneEntry map = SayuneData.getInstance().getMap(zone.getMapId());
		if (map == null)
		{
			player.sendMessage("This zone is not handled yet!!");
			PacketLogger.warning(getClass().getSimpleName() + ": " + player + " Requested sayune on unhandled map zone " + zone.getName());
			return;
		}
		
		final SayuneRequest request = new SayuneRequest(player, map.getId());
		if (player.addRequest(request))
		{
			request.move(player, 0);
		}
	}
}
