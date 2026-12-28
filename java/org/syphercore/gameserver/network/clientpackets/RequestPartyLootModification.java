package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.PartyDistributionType;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;

public class RequestPartyLootModification extends ClientPacket
{
	private int _partyDistributionTypeId;
	
	@Override
	protected void readImpl()
	{
		_partyDistributionTypeId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final PartyDistributionType partyDistributionType = PartyDistributionType.findById(_partyDistributionTypeId);
		if (partyDistributionType == null)
		{
			return;
		}
		
		final Party party = player.getParty();
		if ((party == null) || !party.isLeader(player) || (partyDistributionType == party.getDistributionType()))
		{
			return;
		}
		party.requestLootChange(partyDistributionType);
	}
}
