package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvePhysicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PvePhysicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_SKILL_DAMAGE);
	}
}
