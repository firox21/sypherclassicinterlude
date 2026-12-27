package org.emrgcore.gameserver.network.clientpackets.commission;

import org.emrgcore.gameserver.instancemanager.ItemCommissionManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.commission.ExCloseCommission;
import org.emrgcore.gameserver.network.serverpackets.commission.ExResponseCommissionItemList;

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
