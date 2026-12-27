package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class SkillMasteryRate extends AbstractStatPercentEffect
{
	public SkillMasteryRate(StatSet params)
	{
		super(params, Stat.SKILL_MASTERY_RATE);
	}
}
