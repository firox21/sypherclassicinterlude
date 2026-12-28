package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExPVPMatchCCRecord extends ServerPacket
{
	public static final int INITIALIZE = 0;
	public static final int UPDATE = 1;
	public static final int FINISH = 2;
	
	private final int _state;
	private final Map<Player, Integer> _players;
	
	public ExPVPMatchCCRecord(int state, Map<Player, Integer> players)
	{
		_state = state;
		_players = players;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PVP_MATCH_CCRECORD.writeId(this, buffer);
		buffer.writeInt(_state); // 0 - initialize, 1 - update, 2 - finish
		buffer.writeInt(Math.min(_players.size(), 25));
		int counter = 0;
		for (Entry<Player, Integer> entry : _players.entrySet())
		{
			counter++;
			if (counter > 25)
			{
				break;
			}
			buffer.writeString(entry.getKey().getName());
			buffer.writeInt(entry.getValue());
		}
	}
}
