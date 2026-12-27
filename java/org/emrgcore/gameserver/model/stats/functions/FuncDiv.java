package org.emrgcore.gameserver.model.stats.functions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.conditions.Condition;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.stats.Stat;

/**
 * Returns the initial value divided the function value, if the condition are met.
 */
public class FuncDiv extends AbstractFunction
{
	public FuncDiv(Stat stat, int order, Object owner, double value, Condition applyCond)
	{
		super(stat, order, owner, value, applyCond);
	}
	
	@Override
	public double calc(Creature effector, Creature effected, Skill skill, double initVal)
	{
		if ((getApplyCond() == null) || getApplyCond().test(effector, effected, skill))
		{
			try
			{
				return initVal / getValue();
			}
			catch (Exception e)
			{
				LOG.warning(FuncDiv.class.getSimpleName() + ": Division by zero: " + getValue() + "!");
			}
		}
		return initVal;
	}
}
