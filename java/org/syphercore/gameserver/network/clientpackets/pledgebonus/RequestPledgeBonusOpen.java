package org.syphercore.gameserver.network.clientpackets.pledgebonus;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.pledgebonus.ExPledgeBonusOpen;

public class RequestPledgeBonusOpen extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || (player.getClan() == null))
		{
			return;
		}
		
		player.sendPacket(new ExPledgeBonusOpen(player));
	}
}
