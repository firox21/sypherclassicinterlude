package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExSearchOrc extends ServerPacket
{
	public static final ExSearchOrc STATIC_PACKET = new ExSearchOrc();
	
	private ExSearchOrc()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SEARCH_ORC.writeId(this, buffer);
	}
}
