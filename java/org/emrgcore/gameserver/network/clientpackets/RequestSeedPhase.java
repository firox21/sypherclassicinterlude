package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExShowSeedMapInfo;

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
