package org.emrgcore.gameserver.model.events.impl;

import org.emrgcore.gameserver.model.events.EventType;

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
