package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;

public class SummonRequestHolder
{
	private final Player _summoner;
	private final Location _location;
	
	public SummonRequestHolder(Player summoner)
	{
		_summoner = summoner;
		_location = summoner == null ? null : new Location(summoner.getX(), summoner.getY(), summoner.getZ(), summoner.getHeading());
	}
	
	public Player getSummoner()
	{
		return _summoner;
	}
	
	public Location getLocation()
	{
		return _location;
	}
}
