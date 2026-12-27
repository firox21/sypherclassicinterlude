package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.quest.Quest;
import org.emrgcore.gameserver.model.quest.QuestState;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class GmViewQuestInfo extends ServerPacket
{
	private final Player _player;
	private final Collection<Quest> _questList;
	
	public GmViewQuestInfo(Player player)
	{
		_player = player;
		_questList = player.getAllActiveQuests();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.GM_VIEW_QUEST_INFO.writeId(this, buffer);
		buffer.writeString(_player.getName());
		buffer.writeShort(_questList.size()); // quest count
		for (Quest quest : _questList)
		{
			final QuestState qs = _player.getQuestState(quest.getName());
			buffer.writeInt(quest.getId());
			buffer.writeInt(qs == null ? 0 : qs.getCond());
		}
		buffer.writeShort(0); // some size
		// for size; ddQQ
	}
}
