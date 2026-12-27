package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class SendTradeRequest extends ServerPacket
{
	private final int _senderId;
	
	public SendTradeRequest(int senderId)
	{
		_senderId = senderId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.TRADE_REQUEST.writeId(this, buffer);
		buffer.writeInt(_senderId);
	}
}
