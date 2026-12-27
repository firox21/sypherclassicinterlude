package org.emrgcore.gameserver.model.events.impl.instance;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.instancezone.Instance;

public class OnInstanceLeave implements IBaseEvent
{
	private final Player _player;
	private final Instance _instance;
	
	public OnInstanceLeave(Player player, Instance instance)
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
		return EventType.ON_INSTANCE_LEAVE;
	}
}
