package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
