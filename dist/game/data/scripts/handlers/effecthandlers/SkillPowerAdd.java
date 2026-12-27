package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class SkillPowerAdd extends AbstractStatAddEffect
{
	public SkillPowerAdd(StatSet params)
	{
		super(params, Stat.SKILL_POWER_ADD);
	}
}
