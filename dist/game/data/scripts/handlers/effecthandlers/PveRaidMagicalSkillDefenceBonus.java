package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PveRaidMagicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PveRaidMagicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_MAGICAL_SKILL_DEFENCE);
	}
}
