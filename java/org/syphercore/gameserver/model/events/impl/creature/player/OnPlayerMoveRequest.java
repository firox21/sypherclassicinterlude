package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerMoveRequest implements IBaseEvent
{
	private final Player _player;
	private final Location _location;
	
	public OnPlayerMoveRequest(Player player, Location loc)
	{
		_player = player;
		_location = loc;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Location getLocation()
	{
		return _location;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_MOVE_REQUEST;
	}
}
