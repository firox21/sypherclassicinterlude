package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalSkillPower extends AbstractStatEffect
{
	public PhysicalSkillPower(StatSet params)
	{
		super(params, Stat.PHYSICAL_SKILL_POWER, Stat.SKILL_POWER_ADD);
	}
}
