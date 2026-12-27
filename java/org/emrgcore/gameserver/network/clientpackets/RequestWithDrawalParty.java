package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.PartyMessageType;
import org.emrgcore.gameserver.model.Party;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.matching.MatchingRoom;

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
