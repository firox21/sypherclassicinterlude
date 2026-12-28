package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.PrivateStoreType;
import org.syphercore.gameserver.model.actor.Player;

public class RequestPrivateStoreQuitSell extends ClientPacket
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
		player.standUp();
		player.broadcastUserInfo();
	}
}
