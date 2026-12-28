package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.PartyMessageType;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.matching.MatchingRoom;

public class RequestWithDrawalParty extends ClientPacket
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
		
		final Party party = player.getParty();
		if (party != null)
		{
			if (party.isInDimensionalRift() && !party.getDimensionalRift().getRevivedAtWaitingRoom().contains(player))
			{
				player.sendMessage("You can't exit party when you are in Dimensional Rift.");
			}
			else
			{
				party.removePartyMember(player, PartyMessageType.LEFT);
				
				final MatchingRoom room = player.getMatchingRoom();
				if (room != null)
				{
					room.deleteMember(player, false);
				}
			}
		}
	}
}
