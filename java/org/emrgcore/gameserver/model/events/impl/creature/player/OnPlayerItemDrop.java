package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.Location;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.item.instance.Item;

public class OnPlayerItemDrop implements IBaseEvent
{
	private final Player _player;
	private final Item _item;
	private final Location _loc;
	
	public OnPlayerItemDrop(Player player, Item item, Location loc)
	{
		_player = player;
		_item = item;
		_loc = loc;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public Location getLocation()
	{
		return _loc;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_ITEM_DROP;
	}
}
