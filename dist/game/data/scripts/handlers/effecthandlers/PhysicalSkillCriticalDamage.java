package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalSkillCriticalDamage extends AbstractStatEffect
{
	public PhysicalSkillCriticalDamage(StatSet params)
	{
		super(params, Stat.PHYSICAL_SKILL_CRITICAL_DAMAGE, Stat.PHYSICAL_SKILL_CRITICAL_DAMAGE_ADD);
	}
}
