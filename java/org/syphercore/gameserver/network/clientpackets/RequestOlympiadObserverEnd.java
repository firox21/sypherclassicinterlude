package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

/**
 * format ch c: (id) 0xD0 h: (subid) 0x12
 */
public class RequestOlympiadObserverEnd extends ClientPacket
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
		
		if (player.inObserverMode())
		{
			player.leaveOlympiadObserverMode();
		}
	}
}