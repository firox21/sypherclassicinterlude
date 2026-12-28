package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExGetBossRecord extends ServerPacket
{
	private final Map<Integer, Integer> _bossRecordInfo;
	private final int _ranking;
	private final int _totalPoints;
	
	public ExGetBossRecord(int ranking, int totalScore, Map<Integer, Integer> list)
	{
		_ranking = ranking;
		_totalPoints = totalScore;
		_bossRecordInfo = list;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_GET_BOSS_RECORD.writeId(this, buffer);
		buffer.writeInt(_ranking);
		buffer.writeInt(_totalPoints);
		if (_bossRecordInfo == null)
		{
			buffer.writeInt(0);
			buffer.writeInt(0);
			buffer.writeInt(0);
			buffer.writeInt(0);
		}
		else
		{
			buffer.writeInt(_bossRecordInfo.size()); // list size
			for (Entry<Integer, Integer> entry : _bossRecordInfo.entrySet())
			{
				buffer.writeInt(entry.getKey());
				buffer.writeInt(entry.getValue());
				buffer.writeInt(0); // ??
			}
		}
	}
}
