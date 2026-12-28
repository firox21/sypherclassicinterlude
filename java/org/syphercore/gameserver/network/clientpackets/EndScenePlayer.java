package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.MovieHolder;

public class EndScenePlayer extends ClientPacket
{
	private int _movieId;
	
	@Override
	protected void readImpl()
	{
		_movieId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if ((player == null) || (_movieId == 0))
		{
			return;
		}
		
		final MovieHolder holder = player.getMovieHolder();
		if ((holder == null) || (holder.getMovie().getClientId() != _movieId))
		{
			// PacketLogger.warning("Player " + client + " sent EndScenePlayer with wrong movie id: " + _movieId);
			return;
		}
		
		player.stopMovie();
	}
}