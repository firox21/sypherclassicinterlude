package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicalSkillPower extends AbstractStatEffect
{
	public MagicalSkillPower(StatSet params)
	{
		super(params, Stat.MAGICAL_SKILL_POWER, Stat.SKILL_POWER_ADD);
	}
}