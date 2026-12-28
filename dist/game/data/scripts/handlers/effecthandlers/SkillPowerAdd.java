package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class SkillPowerAdd extends AbstractStatAddEffect
{
	public SkillPowerAdd(StatSet params)
	{
		super(params, Stat.SKILL_POWER_ADD);
	}
}
