package org.emrgcore.gameserver.model.events.impl.instance;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.instancezone.Instance;

public class OnInstanceCreated implements IBaseEvent
{
	private final Instance _instance;
	private final Player _creator;
	
	public OnInstanceCreated(Instance instance, Player creator)
	{
		_instance = instance;
		_creator = creator;
	}
	
	public Instance getInstanceWorld()
	{
		return _instance;
	}
	
	public Player getCreator()
	{
		return _creator;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_INSTANCE_CREATED;
	}
}