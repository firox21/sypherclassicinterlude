package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class TradeDone extends ServerPacket
{
	private final int _num;
	
	public TradeDone(int num)
	{
		_num = num;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.TRADE_DONE.writeId(this, buffer);
		buffer.writeInt(_num);
	}
}
