package org.syphercore.gameserver.model.events.impl;

import org.syphercore.gameserver.model.events.EventType;

public class OnServerStart implements IBaseEvent
{
	public OnServerStart()
	{
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_SERVER_START;
	}
}
