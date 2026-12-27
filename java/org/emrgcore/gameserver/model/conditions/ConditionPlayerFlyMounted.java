package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * The Class ConditionPlayerFlyMounted.
 */
public class ConditionPlayerFlyMounted extends Condition
{
	private final boolean _value;
	
	/**
	 * Instantiates a new condition player fly mounted.
	 * @param value the value
	 */
	public ConditionPlayerFlyMounted(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return !effector.isPlayer() || (effector.asPlayer().isFlyingMounted() == _value);
	}
}
