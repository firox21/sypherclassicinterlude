package org.syphercore.gameserver.model.holders;

public final class SoulCrystal
{
	private final int _level;
	private final int _itemId;
	private final int _leveledItemId;
	
	public SoulCrystal(int level, int itemId, int leveledItemId)
	{
		_level = level;
		_itemId = itemId;
		_leveledItemId = leveledItemId;
	}
	
	public int getItemId()
	{
		return _itemId;
	}
	
	public int getLevel()
	{
		return _level;
	}
	
	public int getLeveledItemId()
	{
		return _leveledItemId;
	}
}