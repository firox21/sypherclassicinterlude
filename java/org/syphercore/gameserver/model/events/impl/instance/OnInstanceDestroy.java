package org.syphercore.gameserver.model.events.impl.instance;

import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.instancezone.Instance;

public class OnInstanceDestroy implements IBaseEvent
{
	private final Instance _instance;
	
	public OnInstanceDestroy(Instance instance)
	{
		_instance = instance;
	}
	
	public Instance getInstanceWorld()
	{
		return _instance;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_INSTANCE_DESTROY;
	}
}