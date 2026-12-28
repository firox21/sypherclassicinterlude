package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExNewSkillToLearnByLevelUp extends ServerPacket
{
	public static final ExNewSkillToLearnByLevelUp STATIC_PACKET = new ExNewSkillToLearnByLevelUp();
	
	private ExNewSkillToLearnByLevelUp()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_NEW_SKILL_TO_LEARN_BY_LEVEL_UP.writeId(this, buffer);
	}
}
