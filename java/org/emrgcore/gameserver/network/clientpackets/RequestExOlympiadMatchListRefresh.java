package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExOlympiadMatchList;

/**
 * Format: (ch)d d: unknown (always 0?)
 */
public class RequestExOlympiadMatchListRefresh extends ClientPacket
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
		
		player.sendPacket(new ExOlympiadMatchList());
	}
}