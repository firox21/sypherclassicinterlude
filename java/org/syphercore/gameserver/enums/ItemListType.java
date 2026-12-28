package org.syphercore.gameserver.enums;

import org.syphercore.gameserver.model.interfaces.IUpdateTypeComponent;

public enum ItemListType implements IUpdateTypeComponent
{
	AUGMENT_BONUS(1),
	ELEMENTAL_ATTRIBUTE(2),
	ENCHANT_EFFECT(4),
	VISUAL_ID(8);
	
	private final int _mask;
	
	private ItemListType(int mask)
	{
		_mask = mask;
	}
	
	@Override
	public int getMask()
	{
		return _mask;
	}
}
