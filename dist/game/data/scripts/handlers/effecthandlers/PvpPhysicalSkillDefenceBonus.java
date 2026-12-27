package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvpPhysicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_SKILL_DEFENCE);
	}
}
