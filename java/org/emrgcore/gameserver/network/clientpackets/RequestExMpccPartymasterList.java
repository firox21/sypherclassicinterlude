package org.emrgcore.gameserver.network.clientpackets;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.emrgcore.gameserver.enums.MatchingRoomType;
import org.emrgcore.gameserver.model.Party;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.matching.MatchingRoom;
import org.emrgcore.gameserver.network.serverpackets.ExMPCCPartymasterList;

public class RequestExMpccPartymasterList extends ClientPacket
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
		if ((room != null) && (room.getRoomType() == MatchingRoomType.COMMAND_CHANNEL))
		{
			final Set<String> leadersName = room.getMembers().stream().map(Player::getParty).filter(Objects::nonNull).map(Party::getLeader).map(Player::getName).collect(Collectors.toSet());
			player.sendPacket(new ExMPCCPartymasterList(leadersName));
		}
	}
}
