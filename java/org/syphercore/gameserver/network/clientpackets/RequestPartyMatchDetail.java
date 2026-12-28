package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.MatchingRoomManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.matching.MatchingRoom;

public class RequestPartyMatchDetail extends ClientPacket
{
	private int _roomId;
	private int _location;
	private int _level;
	
	@Override
	protected void readImpl()
	{
		_roomId = readInt();
		_location = readInt();
		_level = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.isInMatchingRoom())
		{
			return;
		}
		
		final MatchingRoom room = _roomId > 0 ? MatchingRoomManager.getInstance().getPartyMathchingRoom(_roomId) : MatchingRoomManager.getInstance().getPartyMathchingRoom(_location, _level);
		if (room != null)
		{
			room.addMember(player);
		}
	}
}
