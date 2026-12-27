package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.PartyDistributionType;
import org.emrgcore.gameserver.model.Party;
import org.emrgcore.gameserver.model.actor.Player;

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
