package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

public class ConditionTargetPlayable extends Condition
{
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return (effected != null) && effected.isPlayable();
	}
}
