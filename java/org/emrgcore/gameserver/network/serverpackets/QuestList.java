package org.emrgcore.gameserver.network.serverpackets;

import java.util.LinkedList;
import java.util.List;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.quest.QuestState;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class QuestList extends ServerPacket
{
	private final List<QuestState> _activeQuests;
	private final byte[] _oneTimeQuestMask;
	
	public QuestList(Player player)
	{
		_activeQuests = new LinkedList<>();
		_oneTimeQuestMask = new byte[128];
		for (QuestState qs : player.getAllQuestStates())
		{
			final int questId = qs.getQuest().getId();
			if (questId > 0)
			{
				if (qs.isStarted())
				{
					_activeQuests.add(qs);
				}
				else if (qs.isCompleted() && !(((questId > 255) && (questId < 10256)) || (questId > 11023)))
				{
					_oneTimeQuestMask[(questId % 10000) / 8] |= 1 << (questId % 8);
				}
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.QUEST_LIST.writeId(this, buffer);
		buffer.writeShort(_activeQuests.size());
		for (QuestState qs : _activeQuests)
		{
			buffer.writeInt(qs.getQuest().getId());
			buffer.writeInt(qs.getCondBitSet());
		}
		buffer.writeBytes(_oneTimeQuestMask);
	}
}
