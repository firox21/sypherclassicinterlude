package org.syphercore.gameserver.network.clientpackets.commission;

import org.syphercore.gameserver.instancemanager.ItemCommissionManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.commission.ExCloseCommission;
import org.syphercore.gameserver.network.serverpackets.commission.ExResponseCommissionItemList;

public class RequestCommissionRegistrableItemList extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!ItemCommissionManager.isPlayerAllowedToInteract(player))
		{
			player.sendPacket(ExCloseCommission.STATIC_PACKET);
			return;
		}
		
		player.sendPacket(new ExResponseCommissionItemList(player.getInventory().getAvailableItems(false, false, false)));
	}
}
