package org.syphercore.gameserver.model.events.impl.item;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.item.instance.Item;

public class OnItemCreate implements IBaseEvent
{
	private final String _process;
	private final Item _item;
	private final Creature _creature;
	private final Object _reference;
	
	public OnItemCreate(String process, Item item, Creature actor, Object reference)
	{
		_process = process;
		_item = item;
		_creature = actor;
		_reference = reference;
	}
	
	public String getProcess()
	{
		return _process;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public Creature getActiveChar()
	{
		return _creature;
	}
	
	public Object getReference()
	{
		return _reference;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_ITEM_CREATE;
	}
}
