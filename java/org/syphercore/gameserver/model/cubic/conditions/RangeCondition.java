package org.syphercore.gameserver.model.cubic.conditions;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.cubic.Cubic;

public class RangeCondition implements ICubicCondition
{
	private final int _range;
	
	public RangeCondition(int range)
	{
		_range = range;
	}
	
	@Override
	public boolean test(Cubic cubic, Creature owner, WorldObject target)
	{
		return owner.calculateDistance2D(target) <= _range;
	}
}
