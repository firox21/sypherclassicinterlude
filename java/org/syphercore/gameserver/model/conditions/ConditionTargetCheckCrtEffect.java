package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

public class ConditionTargetCheckCrtEffect extends Condition
{
	private final boolean _isCrtEffect;
	
	public ConditionTargetCheckCrtEffect(boolean isCrtEffect)
	{
		_isCrtEffect = isCrtEffect;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if (effected.isNpc())
		{
			return effected.asNpc().getTemplate().canBeCrt() == _isCrtEffect;
		}
		return true;
	}
}
