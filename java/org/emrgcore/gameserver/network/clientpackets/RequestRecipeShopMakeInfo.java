package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.PrivateStoreType;
import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.RecipeShopItemInfo;

public class RequestRecipeShopMakeInfo extends ClientPacket
{
	private int _playerObjectId;
	private int _recipeId;
	
	@Override
	protected void readImpl()
	{
		_playerObjectId = readInt();
		_recipeId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Player shop = World.getInstance().getPlayer(_playerObjectId);
		if ((shop == null) || (shop.getPrivateStoreType() != PrivateStoreType.MANUFACTURE))
		{
			return;
		}
		
		player.sendPacket(new RecipeShopItemInfo(shop, _recipeId));
	}
}
