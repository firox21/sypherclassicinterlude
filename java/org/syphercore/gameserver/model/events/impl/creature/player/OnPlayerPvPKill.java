package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerPvPKill implements IBaseEvent
{
	private final Player _player;
	private final Player _target;
	
	public OnPlayerPvPKill(Player player, Player target)
	{
		_player = player;
		_target = target;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Player getTarget()
	{
		return _target;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_PVP_KILL;
	}
}
