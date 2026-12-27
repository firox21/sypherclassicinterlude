package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.enums.CharacterDeleteFailType;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
