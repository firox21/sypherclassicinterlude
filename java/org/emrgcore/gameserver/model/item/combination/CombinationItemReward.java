package org.emrgcore.gameserver.model.item.combination;

import org.emrgcore.gameserver.model.holders.ItemHolder;

public class CombinationItemReward extends ItemHolder
{
	private final CombinationItemType _type;
	
	public CombinationItemReward(int id, int count, CombinationItemType type)
	{
		super(id, count);
		_type = type;
	}
	
	public CombinationItemType getType()
	{
		return _type;
	}
}
