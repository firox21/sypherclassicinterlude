package org.syphercore.gameserver.network.serverpackets.commission;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.ItemInfo;
import org.syphercore.gameserver.model.commission.CommissionItem;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExResponseCommissionBuyItem extends ServerPacket
{
	public static final ExResponseCommissionBuyItem FAILED = new ExResponseCommissionBuyItem(null);
	
	private final CommissionItem _commissionItem;
	
	public ExResponseCommissionBuyItem(CommissionItem commissionItem)
	{
		_commissionItem = commissionItem;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_RESPONSE_COMMISSION_BUY_ITEM.writeId(this, buffer);
		buffer.writeInt(_commissionItem != null);
		if (_commissionItem != null)
		{
			final ItemInfo itemInfo = _commissionItem.getItemInfo();
			buffer.writeInt(itemInfo.getEnchantLevel());
			buffer.writeInt(itemInfo.getItem().getId());
			buffer.writeLong(itemInfo.getCount());
		}
	}
}
