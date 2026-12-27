package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

public class ConditionMinimumVitalityPoints extends Condition
{
	private final int _count;
	
	public ConditionMinimumVitalityPoints(int count)
	{
		_count = count;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		final Player player = effector.asPlayer();
		if (player != null)
		{
			return player.getVitalityPoints() >= _count;
		}
		return false;
	}
}
