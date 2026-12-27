package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.PrivateStoreType;
import org.emrgcore.gameserver.model.actor.Player;

public class RequestRecipeShopManageQuit extends ClientPacket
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
		
		player.setPrivateStoreType(PrivateStoreType.NONE);
		player.broadcastUserInfo();
		player.standUp();
	}
}
