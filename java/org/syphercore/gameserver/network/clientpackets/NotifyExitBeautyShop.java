package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.enums.UserInfoType;
import org.syphercore.gameserver.model.actor.Player;

public class NotifyExitBeautyShop extends ClientPacket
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
		
		player.broadcastUserInfo(UserInfoType.APPAREANCE);
	}
}
