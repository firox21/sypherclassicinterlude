package org.emrgcore.gameserver.network.clientpackets.primeshop;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.clientpackets.ClientPacket;
import org.emrgcore.gameserver.network.serverpackets.primeshop.ExBRGamePoint;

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