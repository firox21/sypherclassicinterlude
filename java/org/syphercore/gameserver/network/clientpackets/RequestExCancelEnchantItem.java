package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.EnchantItemRequest;
import org.syphercore.gameserver.network.serverpackets.EnchantResult;

public class RequestExCancelEnchantItem extends ClientPacket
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
		
		player.sendPacket(new EnchantResult(2, 0, 0));
		player.removeRequest(EnchantItemRequest.class);
	}
}
