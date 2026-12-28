package org.syphercore.gameserver.model.events.listeners;

import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.ListenersContainer;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.events.returns.AbstractEventReturn;

/**
 * Runnable event listener provides callback operation without any parameters and return object.
 */
public class DummyEventListener extends AbstractEventListener
{
	public DummyEventListener(ListenersContainer container, EventType type, Object owner)
	{
		super(container, type, owner);
	}
	
	@Override
	public <R extends AbstractEventReturn> R executeEvent(IBaseEvent event, Class<R> returnBackClass)
	{
		return null;
	}
}
