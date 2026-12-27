package org.emrgcore.gameserver.network.clientpackets.commission;

import org.emrgcore.gameserver.instancemanager.ItemCommissionManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.commission.CommissionItem;
import org.emrgcore.gameserver.network.SystemMessageId;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.commission.ExCloseCommission;
import org.emrgcore.gameserver.network.serverpackets.commission.ExResponseCommissionBuyInfo;

public class RequestCommissionBuyInfo extends ClientPacket
{
	private long _commissionId;
	
	@Override
	protected void readImpl()
	{
		_commissionId = readLong();
		// readInt(); // CommissionItemType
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
		
		if (!player.isInventoryUnder80(false) || (player.getWeightPenalty() >= 3))
		{
			player.sendPacket(SystemMessageId.IF_THE_WEIGHT_IS_80_OR_MORE_AND_THE_INVENTORY_NUMBER_IS_90_OR_MORE_PURCHASE_CANCELLATION_IS_NOT_POSSIBLE);
			player.sendPacket(ExResponseCommissionBuyInfo.FAILED);
			return;
		}
		
		final CommissionItem commissionItem = ItemCommissionManager.getInstance().getCommissionItem(_commissionId);
		if (commissionItem != null)
		{
			player.sendPacket(new ExResponseCommissionBuyInfo(commissionItem));
		}
		else
		{
			player.sendPacket(SystemMessageId.ITEM_PURCHASE_IS_NOT_AVAILABLE_BECAUSE_THE_CORRESPONDING_ITEM_DOES_NOT_EXIST);
			player.sendPacket(ExResponseCommissionBuyInfo.FAILED);
		}
	}
}
