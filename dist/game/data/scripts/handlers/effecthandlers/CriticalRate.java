package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.conditions.Condition;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.stats.Stat;

public class CriticalRate extends AbstractConditionalHpEffect
{
	public CriticalRate(StatSet params)
	{
		super(params, Stat.CRITICAL_RATE);
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		if (!_conditions.isEmpty())
		{
			for (Condition cond : _conditions)
			{
				if (!cond.test(effected, effected, skill))
				{
					return;
				}
			}
		}
		
		switch (_mode)
		{
			case DIFF:
			{
				effected.getStat().mergeAdd(_addStat, _amount);
				break;
			}
			case PER:
			{
				effected.getStat().mergeMul(_mulStat, (_amount / 100));
				break;
			}
		}
	}
}
