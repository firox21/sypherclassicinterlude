package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExChangeToAwakenedClass extends ServerPacket
{
	private final int _classId;
	
	public ExChangeToAwakenedClass(int classId)
	{
		_classId = classId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_TO_AWAKENED_CLASS.writeId(this, buffer);
		buffer.writeInt(_classId);
	}
}