package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class SkillMasteryRate extends AbstractStatPercentEffect
{
	public SkillMasteryRate(StatSet params)
	{
		super(params, Stat.SKILL_MASTERY_RATE);
	}
}
