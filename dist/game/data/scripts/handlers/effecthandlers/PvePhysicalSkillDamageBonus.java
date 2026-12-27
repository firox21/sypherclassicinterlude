package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvePhysicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PvePhysicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_SKILL_DAMAGE);
	}
}
