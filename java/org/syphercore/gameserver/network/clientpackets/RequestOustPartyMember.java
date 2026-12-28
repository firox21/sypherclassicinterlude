package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.PartyMessageType;
import org.syphercore.gameserver.model.actor.Player;

public class RequestOustPartyMember extends ClientPacket
{
	private String _name;
	
	@Override
	protected void readImpl()
	{
		_name = readString();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.isInParty() && player.getParty().isLeader(player))
		{
			if (player.getParty().isInDimensionalRift() && !player.getParty().getDimensionalRift().getRevivedAtWaitingRoom().contains(player))
			{
				player.sendMessage("You can't dismiss party member when you are in Dimensional Rift.");
			}
			else
			{
				player.getParty().removePartyMember(_name, PartyMessageType.EXPELLED);
			}
		}
	}
}
