package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExShowCastleInfo;
import org.emrgcore.gameserver.network.serverpackets.PartyMemberPosition;

public class RequestAllCastleInfo extends ClientPacket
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
		
		player.sendPacket(new ExShowCastleInfo());
		
		// Update PartyMemberPosition when player is in a party.
		// TODO: Find proper location that this should be sent.
		if (player.isInParty())
		{
			player.sendPacket(new PartyMemberPosition(player.getParty()));
		}
	}
}
