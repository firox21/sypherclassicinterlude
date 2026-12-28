package org.syphercore.gameserver.enums;

import org.syphercore.gameserver.model.interfaces.IUpdateTypeComponent;

public enum GroupType implements IUpdateTypeComponent
{
	NONE(1),
	PARTY(2),
	COMMAND_CHANNEL(4);
	
	private final int _mask;
	
	private GroupType(int mask)
	{
		_mask = mask;
	}
	
	@Override
	public int getMask()
	{
		return _mask;
	}
	
	public static GroupType getByMask(int flag)
	{
		for (GroupType type : values())
		{
			if (type.getMask() == flag)
			{
				return type;
			}
		}
		return null;
	}
}