package org.emrgcore.gameserver.model.holders;

import org.emrgcore.gameserver.model.item.instance.Item;

public class PetItemHolder
{
	private final Item _item;
	
	public PetItemHolder(Item item)
	{
		_item = item;
	}
	
	public Item getItem()
	{
		return _item;
	}
}
