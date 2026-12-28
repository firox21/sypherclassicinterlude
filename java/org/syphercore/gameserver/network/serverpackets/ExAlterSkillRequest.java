package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAlterSkillRequest extends ServerPacket
{
	private final int _currentSkillId;
	private final int _nextSkillId;
	private final int _alterTime;
	
	public ExAlterSkillRequest(int currentSkill, int nextSkill, int alterTime)
	{
		_currentSkillId = currentSkill;
		_nextSkillId = nextSkill;
		_alterTime = alterTime;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ALTER_SKILL_REQUEST.writeId(this, buffer);
		buffer.writeInt(_nextSkillId);
		buffer.writeInt(_currentSkillId);
		buffer.writeInt(_alterTime);
	}
}
