package org.syphercore.gameserver.network.clientpackets.vip;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.vip.ReceiveVipProductList;

public class RequestVipProductList extends ClientPacket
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
		
		player.sendPacket(new ReceiveVipProductList(player));
	}
}
