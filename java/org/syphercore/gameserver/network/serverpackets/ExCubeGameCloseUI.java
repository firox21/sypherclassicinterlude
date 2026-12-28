package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 * Close Minigame Waiting List
 */
public class ExCubeGameCloseUI extends ServerPacket
{
	public static final ExCubeGameCloseUI STATIC_PACKET = new ExCubeGameCloseUI();
	
	private ExCubeGameCloseUI()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BLOCK_UP_SET_LIST.writeId(this, buffer);
		buffer.writeInt(0xffffffff);
	}
}
