package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.MatchingRoomType;
import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.matching.MatchingRoom;

public class RequestExOustFromMpccRoom extends ClientPacket
{
	private int _objectId;
	
	@Override
	protected void readImpl()
	{
		_objectId = readInt();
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
			final Player target = World.getInstance().getPlayer(_objectId);
			if (target != null)
			{
				room.deleteMember(target, true);
			}
		}
	}
}
