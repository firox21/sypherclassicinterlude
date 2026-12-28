package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.ItemContainer;

public class OnPlayerClanWHItemTransfer implements IBaseEvent
{
	private final String _process;
	private final Player _player;
	private final Item _item;
	private final long _count;
	private final ItemContainer _container;
	
	public OnPlayerClanWHItemTransfer(String process, Player player, Item item, long count, ItemContainer container)
	{
		_process = process;
		_player = player;
		_item = item;
		_count = count;
		_container = container;
	}
	
	public String getProcess()
	{
		return _process;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public long getCount()
	{
		return _count;
	}
	
	public ItemContainer getContainer()
	{
		return _container;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_CLAN_WH_ITEM_TRANSFER;
	}
}
