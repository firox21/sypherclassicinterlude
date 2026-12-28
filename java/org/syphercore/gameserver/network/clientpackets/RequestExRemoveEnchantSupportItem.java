package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.request.EnchantItemRequest;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.serverpackets.ExRemoveEnchantSupportItemResult;

public class RequestExRemoveEnchantSupportItem extends ClientPacket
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
		
		final EnchantItemRequest request = player.getRequest(EnchantItemRequest.class);
		if ((request == null) || request.isProcessing())
		{
			return;
		}
		
		final Item supportItem = request.getSupportItem();
		if ((supportItem == null) || (supportItem.getCount() < 1))
		{
			request.setSupportItem(Player.ID_NONE);
		}
		
		request.setTimestamp(System.currentTimeMillis());
		player.sendPacket(ExRemoveEnchantSupportItemResult.STATIC_PACKET);
	}
}
