package org.syphercore.gameserver.network.clientpackets.primeshop;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.primeshop.ExBRGamePoint;

public class RequestBRGamePoint extends ClientPacket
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
		
		player.reloadPrimePoints();
		player.sendPacket(new ExBRGamePoint(player));
	}
}