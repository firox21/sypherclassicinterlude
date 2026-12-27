package org.emrgcore.gameserver.model.events.impl.item;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.item.instance.Item;

public class OnItemTalk implements IBaseEvent
{
	private final Item _item;
	private final Player _player;
	
	public OnItemTalk(Item item, Player player)
	{
		_item = item;
		_player = player;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_ITEM_TALK;
	}
}
