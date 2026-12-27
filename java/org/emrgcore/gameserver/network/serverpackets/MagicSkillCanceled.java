package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class MagicSkillCanceled extends ServerPacket
{
	private final int _objectId;
	
	public MagicSkillCanceled(int objectId)
	{
		_objectId = objectId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.MAGIC_SKILL_CANCELED.writeId(this, buffer);
		buffer.writeInt(_objectId);
	}
}
