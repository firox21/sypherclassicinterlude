package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PveRaidPhysicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PveRaidPhysicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_PHYSICAL_SKILL_DEFENCE);
	}
}
