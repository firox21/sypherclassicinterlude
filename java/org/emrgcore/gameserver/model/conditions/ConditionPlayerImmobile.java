package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

public class ConditionPlayerImmobile extends Condition
{
	private final boolean _value;
	
	public ConditionPlayerImmobile(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final boolean isImmobile = !effector.isMovementDisabled();
		return _value == isImmobile;
	}
}
