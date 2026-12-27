package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class NetPing extends ServerPacket
{
	private final int _onlineTime;
	
	public NetPing(int onlineTime)
	{
		_onlineTime = onlineTime;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.NET_PING.writeId(this, buffer);
		buffer.writeInt(_onlineTime);
	}
}