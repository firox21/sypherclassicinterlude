package org.syphercore.gameserver.model.events.impl.instance;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.instancezone.Instance;

public class OnInstanceEnter implements IBaseEvent
{
	private final Player _player;
	private final Instance _instance;
	
	public OnInstanceEnter(Player player, Instance instance)
	{
		_player = player;
		_instance = instance;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Instance getInstanceWorld()
	{
		return _instance;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_INSTANCE_ENTER;
	}
}