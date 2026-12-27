package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PveRaidPhysicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PveRaidPhysicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_PHYSICAL_SKILL_DAMAGE);
	}
}
