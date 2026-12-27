package org.emrgcore.gameserver.network.clientpackets.compound;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.actor.request.CompoundRequest;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;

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
