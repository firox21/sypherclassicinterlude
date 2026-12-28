package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

public class ConditionPlayerDualclass extends Condition
{
	private final boolean _value;
	
	public ConditionPlayerDualclass(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if (!effector.isPlayer())
		{
			return true;
		}
		
		return effector.asPlayer().isDualClassActive() == _value;
	}
}
