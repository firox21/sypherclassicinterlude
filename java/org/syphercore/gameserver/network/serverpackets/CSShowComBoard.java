package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class CSShowComBoard extends ServerPacket
{
	private final byte[] _html;
	
	public CSShowComBoard(byte[] html)
	{
		_html = html;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SHOW_BOARD.writeId(this, buffer);
		buffer.writeByte(1); // c4 1 to show community 00 to hide
		buffer.writeBytes(_html);
	}
}
