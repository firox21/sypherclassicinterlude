package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.itemcontainer.ItemContainer;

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
