package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * The Class ConditionTargetNone.
 */
public class ConditionTargetNone extends Condition
{
	/**
	 * Instantiates a new condition target none.
	 */
	public ConditionTargetNone()
	{
		//
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return effected == null;
	}
}
