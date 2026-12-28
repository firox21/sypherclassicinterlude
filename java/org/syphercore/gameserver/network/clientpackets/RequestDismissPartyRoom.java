package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.MatchingRoomType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.matching.MatchingRoom;

public class RequestDismissPartyRoom extends ClientPacket
{
	private int _roomid;
	
	@Override
	protected void readImpl()
	{
		_roomid = readInt();
		readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final MatchingRoom room = player.getMatchingRoom();
		if ((room == null) || (room.getId() != _roomid) || (room.getRoomType() != MatchingRoomType.PARTY) || (room.getLeader() != player))
		{
			return;
		}
		
		room.disbandRoom();
	}
}
