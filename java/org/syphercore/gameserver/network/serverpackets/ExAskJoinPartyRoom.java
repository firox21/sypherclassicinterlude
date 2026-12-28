package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAskJoinPartyRoom extends ServerPacket
{
	private final String _charName;
	private final String _roomName;
	
	public ExAskJoinPartyRoom(Player player)
	{
		_charName = player.getName();
		_roomName = player.getMatchingRoom().getTitle();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ASK_JOIN_PARTY_ROOM.writeId(this, buffer);
		buffer.writeString(_charName);
		buffer.writeString(_roomName);
	}
}
