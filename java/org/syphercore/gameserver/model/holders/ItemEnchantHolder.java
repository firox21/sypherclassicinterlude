package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.model.StatSet;

public class ItemEnchantHolder extends ItemHolder
{
	private final int _enchantLevel;
	
	public ItemEnchantHolder(StatSet set)
	{
		super(set);
		_enchantLevel = 0;
	}
	
	public ItemEnchantHolder(int id, long count)
	{
		super(id, count);
		_enchantLevel = 0;
	}
	
	public ItemEnchantHolder(int id, long count, int enchantLevel)
	{
		super(id, count);
		_enchantLevel = enchantLevel;
	}
	
	/**
	 * @return enchant level of items contained in this object
	 */
	public int getEnchantLevel()
	{
		return _enchantLevel;
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if (!(obj instanceof ItemEnchantHolder objInstance))
		{
			return false;
		}
		else if (obj == this)
		{
			return true;
		}
		return (getId() == objInstance.getId()) && ((getCount() == objInstance.getCount()) && (_enchantLevel == objInstance.getEnchantLevel()));
	}
	
	@Override
	public String toString()
	{
		return "[" + getClass().getSimpleName() + "] ID: " + getId() + ", count: " + getCount() + ", enchant level: " + _enchantLevel;
	}
}
