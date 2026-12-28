package org.syphercore.gameserver.network.clientpackets.compound;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.CompoundRequest;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;

public class RequestNewEnchantClose extends ClientPacket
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
		
		player.removeRequest(CompoundRequest.class);
	}
}
