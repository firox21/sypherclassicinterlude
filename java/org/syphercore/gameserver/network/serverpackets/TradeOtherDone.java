package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class TradeOtherDone extends ServerPacket
{
	public static final TradeOtherDone STATIC_PACKET = new TradeOtherDone();
	
	private TradeOtherDone()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.TRADE_PRESS_OTHER_OK.writeId(this, buffer);
	}
}
