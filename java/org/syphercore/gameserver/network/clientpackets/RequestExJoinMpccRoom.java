package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.MatchingRoomManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.matching.MatchingRoom;

public class RequestExJoinMpccRoom extends ClientPacket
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
		if ((player == null) || (player.getMatchingRoom() != null))
		{
			return;
		}
		
		final MatchingRoom room = MatchingRoomManager.getInstance().getCCMatchingRoom(_roomId);
		if (room != null)
		{
			room.addMember(player);
		}
	}
}
