package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.handler.BypassHandler;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * format ch c: (id) 0xD0 h: (subid) 0x13
 */
public class RequestOlympiadMatchList extends ClientPacket
{
	private static final String COMMAND = "arenalist";
	
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || !player.inObserverMode())
		{
			return;
		}
		
		final IBypassHandler handler = BypassHandler.getInstance().getHandler(COMMAND);
		if (handler != null)
		{
			handler.useBypass(COMMAND, player, null);
		}
	}
}