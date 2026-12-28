package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.enums.StatType;

/**
 * This class describes a RecipeList statUse and altStatChange component.
 */
public class RecipeStatHolder
{
	/** The Identifier of the statType */
	private final StatType _type;
	
	/** The value of the statType */
	private final int _value;
	
	/**
	 * Constructor of RecipeStatHolder.
	 * @param type
	 * @param value
	 */
	public RecipeStatHolder(String type, int value)
	{
		_type = Enum.valueOf(StatType.class, type);
		_value = value;
	}
	
	/**
	 * @return the the type of the RecipeStatHolder.
	 */
	public StatType getType()
	{
		return _type;
	}
	
	/**
	 * @return the value of the RecipeStatHolder.
	 */
	public int getValue()
	{
		return _value;
	}
}
