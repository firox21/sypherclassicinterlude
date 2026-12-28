package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PveRaidPhysicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PveRaidPhysicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_PHYSICAL_SKILL_DAMAGE);
	}
}
