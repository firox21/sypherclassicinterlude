package org.syphercore.gameserver.network.serverpackets;

import java.util.ArrayList;
import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.holders.NpcLogListHolder;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.NpcStringId;
import org.syphercore.gameserver.network.ServerPackets;

public class ExQuestNpcLogList extends ServerPacket
{
	private final int _questId;
	private final List<NpcLogListHolder> _npcLogList = new ArrayList<>();
	
	public ExQuestNpcLogList(int questId)
	{
		_questId = questId;
	}
	
	public void addNpc(int npcId, int count)
	{
		_npcLogList.add(new NpcLogListHolder(npcId, false, count));
	}
	
	public void addNpcString(NpcStringId npcStringId, int count)
	{
		_npcLogList.add(new NpcLogListHolder(npcStringId.getId(), true, count));
	}
	
	public void add(NpcLogListHolder holder)
	{
		_npcLogList.add(holder);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_QUEST_NPC_LOG_LIST.writeId(this, buffer);
		buffer.writeInt(_questId);
		buffer.writeByte(_npcLogList.size());
		for (NpcLogListHolder holder : _npcLogList)
		{
			buffer.writeInt(holder.isNpcString() ? holder.getId() : holder.getId() + 1000000);
			buffer.writeByte(holder.isNpcString());
			buffer.writeInt(holder.getCount());
		}
	}
}