package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ExShowSeedMapInfo;

/**
 * RequestSeedPhase client packet
 */
public class RequestSeedPhase extends ClientPacket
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
		player.sendPacket(ExShowSeedMapInfo.STATIC_PACKET);
	}
}
