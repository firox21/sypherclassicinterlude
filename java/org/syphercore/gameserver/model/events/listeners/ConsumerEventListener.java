package org.syphercore.gameserver.model.events.listeners;

import java.util.function.Consumer;

import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.ListenersContainer;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.events.returns.AbstractEventReturn;

/**
 * Consumer event listener provides callback operation without any return object.
 */
public class ConsumerEventListener extends AbstractEventListener
{
	private final Consumer<IBaseEvent> _callback;
	
	@SuppressWarnings("unchecked")
	public ConsumerEventListener(ListenersContainer container, EventType type, Consumer<? extends IBaseEvent> callback, Object owner)
	{
		super(container, type, owner);
		_callback = (Consumer<IBaseEvent>) callback;
	}
	
	@Override
	public <R extends AbstractEventReturn> R executeEvent(IBaseEvent event, Class<R> returnBackClass)
	{
		_callback.accept(event);
		return null;
	}
}
