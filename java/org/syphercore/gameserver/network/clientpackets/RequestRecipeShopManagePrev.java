package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.RecipeShopSellList;

public class RequestRecipeShopManagePrev extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null))
		{
			return;
		}
		else if (player.isAlikeDead() || (player.getTarget() == null) || !player.getTarget().isPlayer())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.sendPacket(new RecipeShopSellList(player, player.getTarget().asPlayer()));
	}
}
