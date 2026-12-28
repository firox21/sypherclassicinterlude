package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.MatchingRoomType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.matching.MatchingRoom;

public class RequestWithdrawPartyRoom extends ClientPacket
{
	private int _roomId;
	
	@Override
	protected void readImpl()
	{
		_roomId = readInt();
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
		if (room == null)
		{
			return;
		}
		
		if ((room.getId() != _roomId) || (room.getRoomType() != MatchingRoomType.PARTY))
		{
			return;
		}
		
		room.deleteMember(player, false);
	}
}
