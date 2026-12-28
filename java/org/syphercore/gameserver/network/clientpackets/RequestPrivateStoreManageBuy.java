package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

public class RequestPrivateStoreManageBuy extends ClientPacket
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
		
		player.tryOpenPrivateBuyStore();
	}
}
