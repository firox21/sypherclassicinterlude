package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.DuelManager;
import org.emrgcore.gameserver.model.actor.Player;

/**
 * Format:(ch) just a trigger
 */
public class RequestDuelSurrender extends ClientPacket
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
		
		DuelManager.getInstance().doSurrender(player);
	}
}
