package org.syphercore.gameserver.network.serverpackets.commission;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.commission.CommissionItem;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.AbstractItemPacket;

public class ExResponseCommissionBuyInfo extends AbstractItemPacket
{
	public static final ExResponseCommissionBuyInfo FAILED = new ExResponseCommissionBuyInfo(null);
	
	private final CommissionItem _commissionItem;
	
	public ExResponseCommissionBuyInfo(CommissionItem commissionItem)
	{
		_commissionItem = commissionItem;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_RESPONSE_COMMISSION_BUY_INFO.writeId(this, buffer);
		buffer.writeInt(_commissionItem != null);
		if (_commissionItem != null)
		{
			buffer.writeLong(_commissionItem.getPricePerUnit());
			buffer.writeLong(_commissionItem.getCommissionId());
			buffer.writeInt(0); // CommissionItemType seems client does not really need it.
			writeItem(_commissionItem.getItemInfo(), buffer);
		}
	}
}
