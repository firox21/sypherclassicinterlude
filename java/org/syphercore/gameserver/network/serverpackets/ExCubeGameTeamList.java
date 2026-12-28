package org.syphercore.gameserver.network.serverpackets;

import java.util.List;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExCubeGameTeamList extends ServerPacket
{
	// Players Lists
	private final List<Player> _bluePlayers;
	private final List<Player> _redPlayers;
	// Common Values
	private final int _roomNumber;
	
	/**
	 * Show Minigame Waiting List to Player
	 * @param redPlayers Red Players List
	 * @param bluePlayers Blue Players List
	 * @param roomNumber Arena/Room ID
	 */
	public ExCubeGameTeamList(List<Player> redPlayers, List<Player> bluePlayers, int roomNumber)
	{
		_redPlayers = redPlayers;
		_bluePlayers = bluePlayers;
		_roomNumber = roomNumber - 1;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BLOCK_UP_SET_LIST.writeId(this, buffer);
		buffer.writeInt(0);
		buffer.writeInt(_roomNumber);
		buffer.writeInt(0xffffffff);
		buffer.writeInt(_bluePlayers.size());
		for (Player player : _bluePlayers)
		{
			buffer.writeInt(player.getObjectId());
			buffer.writeString(player.getName());
		}
		buffer.writeInt(_redPlayers.size());
		for (Player player : _redPlayers)
		{
			buffer.writeInt(player.getObjectId());
			buffer.writeString(player.getName());
		}
	}
}
