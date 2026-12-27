package org.emrgcore.gameserver.model.holders;

import org.emrgcore.gameserver.enums.TryMixCubeResultType;

public class AlchemyResult extends ItemHolder
{
	private final TryMixCubeResultType _type;
	
	public AlchemyResult(int id, long count, TryMixCubeResultType type)
	{
		super(id, count);
		_type = type;
	}
	
	public TryMixCubeResultType getType()
	{
		return _type;
	}
}
