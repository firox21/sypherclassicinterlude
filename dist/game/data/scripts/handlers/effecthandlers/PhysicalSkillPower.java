package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PhysicalSkillPower extends AbstractStatEffect
{
	public PhysicalSkillPower(StatSet params)
	{
		super(params, Stat.PHYSICAL_SKILL_POWER, Stat.SKILL_POWER_ADD);
	}
}
