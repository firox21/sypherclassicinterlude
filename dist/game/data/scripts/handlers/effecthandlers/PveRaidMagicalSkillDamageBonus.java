package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PveRaidMagicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PveRaidMagicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_MAGICAL_SKILL_DAMAGE);
	}
}
