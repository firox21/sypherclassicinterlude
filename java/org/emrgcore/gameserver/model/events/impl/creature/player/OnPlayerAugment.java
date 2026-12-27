package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.VariationInstance;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.item.instance.Item;

public class OnPlayerAugment implements IBaseEvent
{
	private final Player _player;
	private final Item _item;
	private final VariationInstance _augmentation;
	private final boolean _isAugment; // true = is being augmented // false = augment is being removed
	
	public OnPlayerAugment(Player player, Item item, VariationInstance augment, boolean isAugment)
	{
		_player = player;
		_item = item;
		_augmentation = augment;
		_isAugment = isAugment;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public VariationInstance getAugmentation()
	{
		return _augmentation;
	}
	
	public boolean isAugment()
	{
		return _isAugment;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_AUGMENT;
	}
}
