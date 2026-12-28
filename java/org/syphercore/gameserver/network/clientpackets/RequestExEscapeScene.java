package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.MovieHolder;

public class RequestExEscapeScene extends ClientPacket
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
		
		final MovieHolder holder = player.getMovieHolder();
		if (holder == null)
		{
			return;
		}
		
		holder.playerEscapeVote(player);
	}
}