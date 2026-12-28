package org.syphercore.gameserver.model.holders;

import org.syphercore.gameserver.enums.AttributeType;
import org.syphercore.gameserver.enums.ElementalItemType;

public class ElementalItemHolder
{
	private final int _itemId;
	private final AttributeType _element;
	private final ElementalItemType _type;
	private final int _power;
	
	public ElementalItemHolder(int itemId, AttributeType element, ElementalItemType type, int power)
	{
		_itemId = itemId;
		_element = element;
		_type = type;
		_power = power;
	}
	
	public int getItemId()
	{
		return _itemId;
	}
	
	public AttributeType getElement()
	{
		return _element;
	}
	
	public ElementalItemType getType()
	{
		return _type;
	}
	
	public int getPower()
	{
		return _power;
	}
}
