package org.syphercore.gameserver.enums;

public enum ElementalItemType
{
	STONE(3),
	STONE_SUPER(3),
	CRYSTAL(6),
	CRYSTAL_SUPER(6),
	JEWEL(9),
	ENERGY(12);
	
	private final int _maxLevel;
	
	ElementalItemType(int maxLevel)
	{
		_maxLevel = maxLevel;
	}
	
	public int getMaxLevel()
	{
		return _maxLevel;
	}
}
