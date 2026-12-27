package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PhysicalSkillCriticalRate extends AbstractStatEffect
{
	public PhysicalSkillCriticalRate(StatSet params)
	{
		super(params, Stat.CRITICAL_RATE_SKILL);
	}
}
