package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvePhysicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PvePhysicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_SKILL_DEFENCE);
	}
}
