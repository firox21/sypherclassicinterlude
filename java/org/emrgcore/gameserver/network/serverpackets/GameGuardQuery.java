package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

/**
 * Lets drink to code!
 */
public class GameGuardQuery extends ServerPacket
{
	public static final GameGuardQuery STATIC_PACKET = new GameGuardQuery();
	
	private GameGuardQuery()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.GAME_GUARD_QUERY.writeId(this, buffer);
		buffer.writeInt(0x27533DD9);
		buffer.writeInt(0x2E72A51D);
		buffer.writeInt(0x2017038B);
		buffer.writeInt(0xC35B1EA3);
	}
}
