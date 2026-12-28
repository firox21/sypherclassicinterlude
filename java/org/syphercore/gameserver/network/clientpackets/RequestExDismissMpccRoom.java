package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.MatchingRoomType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.matching.MatchingRoom;

public class RequestExDismissMpccRoom extends ClientPacket
{
	@Override
	protected void readImpl()
	{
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
		if ((room != null) && (room.getLeader() == player) && (room.getRoomType() == MatchingRoomType.COMMAND_CHANNEL))
		{
			room.disbandRoom();
		}
	}
}
