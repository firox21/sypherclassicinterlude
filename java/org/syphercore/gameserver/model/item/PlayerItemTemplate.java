package org.syphercore.gameserver.model.item;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.holders.ItemHolder;

public class PlayerItemTemplate extends ItemHolder
{
	private final boolean _equipped;
	
	/**
	 * @param set the set containing the values for this object
	 */
	public PlayerItemTemplate(StatSet set)
	{
		super(set.getInt("id"), set.getInt("count"));
		_equipped = set.getBoolean("equipped", false);
	}
	
	/**
	 * @return {@code true} if the items is equipped upon character creation, {@code false} otherwise
	 */
	public boolean isEquipped()
	{
		return _equipped;
	}
}