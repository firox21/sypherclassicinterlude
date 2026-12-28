package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.CharacterDeleteFailType;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class CharDeleteFail extends ServerPacket
{
	private final int _error;
	
	public CharDeleteFail(CharacterDeleteFailType type)
	{
		_error = type.ordinal();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.CHARACTER_DELETE_FAIL.writeId(this, buffer);
		buffer.writeInt(_error);
	}
}
