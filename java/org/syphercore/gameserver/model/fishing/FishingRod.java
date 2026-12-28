package org.syphercore.gameserver.model.fishing;

import org.syphercore.gameserver.model.StatSet;

/**
 * Class for the Fishing Rod object.
 */
public class FishingRod
{
	private final int _fishingRodId;
	private final int _fishingRodItemId;
	private final int _fishingRodLevel;
	private final String _fishingRodName;
	private final double _fishingRodDamage;
	
	public FishingRod(StatSet set)
	{
		_fishingRodId = set.getInt("fishingRodId");
		_fishingRodItemId = set.getInt("fishingRodItemId");
		_fishingRodLevel = set.getInt("fishingRodLevel");
		_fishingRodName = set.getString("fishingRodName");
		_fishingRodDamage = set.getDouble("fishingRodDamage");
	}
	
	/**
	 * @return the fishing rod Id.
	 */
	public int getFishingRodId()
	{
		return _fishingRodId;
	}
	
	/**
	 * @return the fishing rod Item Id.
	 */
	public int getFishingRodItemId()
	{
		return _fishingRodItemId;
	}
	
	/**
	 * @return the fishing rod Level.
	 */
	public int getFishingRodLevel()
	{
		return _fishingRodLevel;
	}
	
	/**
	 * @return the fishing rod Item Name.
	 */
	public String getFishingRodItemName()
	{
		return _fishingRodName;
	}
	
	/**
	 * @return the fishing rod Damage.
	 */
	public double getFishingRodDamage()
	{
		return _fishingRodDamage;
	}
}