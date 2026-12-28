package org.syphercore.gameserver.model.events.impl.item;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.item.instance.Item;

public class OnItemBypassEvent implements IBaseEvent
{
	private final Item _item;
	private final Player _player;
	private final String _event;
	
	public OnItemBypassEvent(Item item, Player player, String event)
	{
		_item = item;
		_player = player;
		_event = event;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public String getEvent()
	{
		return _event;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_ITEM_BYPASS_EVENT;
	}
}
