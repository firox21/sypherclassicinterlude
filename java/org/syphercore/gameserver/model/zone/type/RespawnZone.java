package org.syphercore.gameserver.model.zone.type;

import java.util.EnumMap;
import java.util.Map;

import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.ZoneRespawn;

/**
 * Respawn zone implementation.
 */
public class RespawnZone extends ZoneRespawn
{
	private final Map<Race, String> _raceRespawnPoint = new EnumMap<>(Race.class);
	
	public RespawnZone(int id)
	{
		super(id);
	}
	
	@Override
	protected void onEnter(Creature creature)
	{
	}
	
	@Override
	protected void onExit(Creature creature)
	{
	}
	
	public void addRaceRespawnPoint(String race, String point)
	{
		_raceRespawnPoint.put(Race.valueOf(race), point);
	}
	
	public Map<Race, String> getAllRespawnPoints()
	{
		return _raceRespawnPoint;
	}
	
	public String getRespawnPoint(Player player)
	{
		return _raceRespawnPoint.get(player.getRace());
	}
}
