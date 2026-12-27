package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.serverpackets.PledgePowerGradeList;

/**
 * Format: (ch)
 */
public class RequestPledgePowerGradeList extends ClientPacket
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
		
		final Clan clan = player.getClan();
		if (clan != null)
		{
			player.sendPacket(new PledgePowerGradeList(clan.getAllRankPrivs()));
		}
	}
}