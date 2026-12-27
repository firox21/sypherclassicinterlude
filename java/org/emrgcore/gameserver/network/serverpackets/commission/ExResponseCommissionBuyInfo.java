package org.emrgcore.gameserver.network.serverpackets.commission;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.commission.CommissionItem;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.AbstractItemPacket;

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
