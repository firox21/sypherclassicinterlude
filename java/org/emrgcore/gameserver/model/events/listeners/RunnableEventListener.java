package org.emrgcore.gameserver.model.events.listeners;

import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.ListenersContainer;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.events.returns.AbstractEventReturn;

/**
 * Runnable event listener provides callback operation without any parameters and return object.
 */
public class RunnableEventListener extends AbstractEventListener
{
	private final Runnable _callback;
	
	public RunnableEventListener(ListenersContainer container, EventType type, Runnable callback, Object owner)
	{
		super(container, type, owner);
		_callback = callback;
	}
	
	@Override
	public <R extends AbstractEventReturn> R executeEvent(IBaseEvent event, Class<R> returnBackClass)
	{
		_callback.run();
		return null;
	}
}
