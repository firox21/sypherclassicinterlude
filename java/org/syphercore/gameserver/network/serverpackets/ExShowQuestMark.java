package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowQuestMark extends ServerPacket
{
	private final int _questId;
	private final int _questState;
	
	public ExShowQuestMark(int questId, int questState)
	{
		_questId = questId;
		_questState = questState;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_QUEST_MARK.writeId(this, buffer);
		buffer.writeInt(_questId);
		buffer.writeInt(_questState);
	}
}
