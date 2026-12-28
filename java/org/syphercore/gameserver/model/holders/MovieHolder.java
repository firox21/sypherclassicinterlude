package org.syphercore.gameserver.model.holders;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.syphercore.gameserver.enums.Movie;
import org.syphercore.gameserver.model.actor.Player;

public class MovieHolder
{
	private final Movie _movie;
	private final List<Player> _players;
	private final Collection<Player> _votedPlayers = ConcurrentHashMap.newKeySet();
	
	public MovieHolder(List<Player> players, Movie movie)
	{
		_players = players;
		_movie = movie;
		_players.forEach(p -> p.playMovie(this));
	}
	
	public Movie getMovie()
	{
		return _movie;
	}
	
	public void playerEscapeVote(Player player)
	{
		if (_votedPlayers.contains(player) || !_players.contains(player) || !_movie.isEscapable())
		{
			return;
		}
		
		_votedPlayers.add(player);
		
		if (((_votedPlayers.size() * 100) / _players.size()) >= 50)
		{
			_players.forEach(Player::stopMovie);
		}
	}
	
	public List<Player> getPlayers()
	{
		return _players;
	}
	
	public Collection<Player> getVotedPlayers()
	{
		return _votedPlayers;
	}
}