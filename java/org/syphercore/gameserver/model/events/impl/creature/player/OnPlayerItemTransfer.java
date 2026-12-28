package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.ItemContainer;

public class OnPlayerItemTransfer implements IBaseEvent
{
	private final Player _player;
	private final Item _item;
	private final ItemContainer _container;
	
	public OnPlayerItemTransfer(Player player, Item item, ItemContainer container)
	{
		_player = player;
		_item = item;
		_container = container;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public ItemContainer getContainer()
	{
		return _container;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_ITEM_TRANSFER;
	}
}
