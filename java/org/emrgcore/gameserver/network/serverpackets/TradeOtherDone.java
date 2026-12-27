package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
