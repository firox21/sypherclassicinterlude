package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * The Class ConditionTargetWeight.
 */
public class ConditionTargetWeight extends Condition
{
	private final int _weight;
	
	/**
	 * Instantiates a new condition player weight.
	 * @param weight the weight
	 */
	public ConditionTargetWeight(int weight)
	{
		_weight = weight;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if ((effected != null) && effected.isPlayer())
		{
			final Player target = effected.asPlayer();
			if (!target.getDietMode() && (target.getMaxLoad() > 0))
			{
				return (((target.getCurrentLoad() - target.getBonusWeightPenalty()) * 100) / target.getMaxLoad()) < _weight;
			}
		}
		return false;
	}
}
