package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
