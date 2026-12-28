package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PveRaidMagicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PveRaidMagicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_MAGICAL_SKILL_DEFENCE);
	}
}
