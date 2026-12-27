package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.MatchingRoomManager;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.matching.MatchingRoom;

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
