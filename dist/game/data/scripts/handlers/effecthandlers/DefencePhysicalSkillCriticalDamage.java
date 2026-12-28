package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

/**
 * Equivalent of DefenceMagicCriticalDamage for physical skills.
 */
public class DefencePhysicalSkillCriticalDamage extends AbstractStatEffect
{
	public DefencePhysicalSkillCriticalDamage(StatSet params)
	{
		super(params, Stat.DEFENCE_PHYSICAL_SKILL_CRITICAL_DAMAGE, Stat.DEFENCE_PHYSICAL_SKILL_CRITICAL_DAMAGE_ADD);
	}
}
