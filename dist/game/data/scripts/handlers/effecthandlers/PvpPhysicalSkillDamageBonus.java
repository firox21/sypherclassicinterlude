package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvpPhysicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_SKILL_DAMAGE);
	}
}
