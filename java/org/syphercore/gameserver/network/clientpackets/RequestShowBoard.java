package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.Config;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.model.actor.Player;

/**
 * RequestShowBoard client packet implementation.
 */
public class RequestShowBoard extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		readInt(); // Unused.
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		CommunityBoardHandler.getInstance().handleParseCommand(Config.BBS_DEFAULT, player);
	}
}
