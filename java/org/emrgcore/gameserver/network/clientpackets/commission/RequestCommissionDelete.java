package org.emrgcore.gameserver.network.clientpackets.commission;

import org.emrgcore.gameserver.instancemanager.ItemCommissionManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.commission.ExCloseCommission;

public class RequestCommissionDelete extends ClientPacket
{
	private long _commissionId;
	
	@Override
	protected void readImpl()
	{
		_commissionId = readLong();
		// readInt(); // CommissionItemType
		// readInt(); // CommissionDurationType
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
		
		ItemCommissionManager.getInstance().deleteItem(player, _commissionId);
	}
}
