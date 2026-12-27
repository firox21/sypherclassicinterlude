package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.enums.UserInfoType;
import org.emrgcore.gameserver.model.actor.Player;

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
