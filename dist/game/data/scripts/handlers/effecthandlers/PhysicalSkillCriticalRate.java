package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalSkillCriticalRate extends AbstractStatEffect
{
	public PhysicalSkillCriticalRate(StatSet params)
	{
		super(params, Stat.CRITICAL_RATE_SKILL);
	}
}
