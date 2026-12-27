package org.emrgcore.gameserver.network.serverpackets.primeshop;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.enums.ExBrProductReplyType;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExBRBuyProduct extends ServerPacket
{
	private final int _reply;
	
	public ExBRBuyProduct(ExBrProductReplyType type)
	{
		_reply = type.getId();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BR_BUY_PRODUCT.writeId(this, buffer);
		buffer.writeInt(_reply);
	}
}
