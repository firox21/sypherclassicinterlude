package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerTransform implements IBaseEvent
{
	private final Player _player;
	private final int _transformId;
	
	public OnPlayerTransform(Player player, int transformId)
	{
		_player = player;
		_transformId = transformId;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getTransformId()
	{
		return _transformId;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_TRANSFORM;
	}
}
