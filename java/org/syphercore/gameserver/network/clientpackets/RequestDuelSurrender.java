package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.DuelManager;
import org.syphercore.gameserver.model.actor.Player;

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
