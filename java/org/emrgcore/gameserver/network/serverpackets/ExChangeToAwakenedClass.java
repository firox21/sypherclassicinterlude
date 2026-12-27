package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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