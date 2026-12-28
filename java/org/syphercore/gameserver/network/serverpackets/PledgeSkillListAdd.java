package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PledgeSkillListAdd extends ServerPacket
{
	private final int _id;
	private final int _level;
	
	public PledgeSkillListAdd(int id, int level)
	{
		_id = id;
		_level = level;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_SKILL_LIST_ADD.writeId(this, buffer);
		buffer.writeInt(_id);
		buffer.writeInt(_level);
	}
}