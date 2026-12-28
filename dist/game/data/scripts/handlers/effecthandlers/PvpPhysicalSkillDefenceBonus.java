package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvpPhysicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_SKILL_DEFENCE);
	}
}
