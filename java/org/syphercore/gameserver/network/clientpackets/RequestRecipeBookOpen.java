package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.RecipeManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.SystemMessageId;

public class RequestRecipeBookOpen extends ClientPacket
{
	private boolean _isDwarvenCraft;
	
	@Override
	protected void readImpl()
	{
		_isDwarvenCraft = (readInt() == 0);
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.isCastingNow())
		{
			player.sendPacket(SystemMessageId.YOUR_RECIPE_BOOK_MAY_NOT_BE_ACCESSED_WHILE_USING_A_SKILL);
			return;
		}
		
		if (player.getActiveRequester() != null)
		{
			player.sendMessage("You may not alter your recipe book while trading.");
			return;
		}
		
		RecipeManager.getInstance().requestBookOpen(player, _isDwarvenCraft);
	}
}
