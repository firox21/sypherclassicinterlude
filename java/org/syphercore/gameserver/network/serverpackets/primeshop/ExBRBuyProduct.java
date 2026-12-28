package org.syphercore.gameserver.network.serverpackets.primeshop;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.ExBrProductReplyType;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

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
