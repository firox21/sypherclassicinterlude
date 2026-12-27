package org.emrgcore.gameserver.network.clientpackets.crystalization;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;

public class RequestCrystallizeItemCancel extends ClientPacket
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
		
		// if (!client.getFloodProtectors().canPerformTransaction())
		// {
		// player.sendMessage("You are crystallizing too fast.");
		// return;
		// }
		if (player.isInCrystallize())
		{
			player.setInCrystallize(false);
		}
	}
}
