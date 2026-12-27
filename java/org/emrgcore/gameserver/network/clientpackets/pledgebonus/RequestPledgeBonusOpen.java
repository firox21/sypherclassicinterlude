package org.emrgcore.gameserver.network.clientpackets.pledgebonus;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.pledgebonus.ExPledgeBonusOpen;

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
