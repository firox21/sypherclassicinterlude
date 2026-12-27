package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.instancemanager.RecipeManager;
import org.emrgcore.gameserver.model.actor.Player;

public class RequestRecipeItemMakeSelf extends ClientPacket
{
	private int _id;
	
	@Override
	protected void readImpl()
	{
		_id = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!getClient().getFloodProtectors().canManufacture())
		{
			return;
		}
		
		if (player.isInStoreMode())
		{
			player.sendMessage("You cannot create items while trading.");
			return;
		}
		
		if (player.isCrafting())
		{
			player.sendMessage("You are currently in Craft Mode.");
			return;
		}
		
		RecipeManager.getInstance().requestMakeItem(player, _id);
	}
}
