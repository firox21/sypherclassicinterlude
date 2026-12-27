package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.handler.CommunityBoardHandler;
import org.emrgcore.gameserver.model.actor.Player;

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
