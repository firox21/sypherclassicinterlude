package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicalSkillPower extends AbstractStatEffect
{
	public MagicalSkillPower(StatSet params)
	{
		super(params, Stat.MAGICAL_SKILL_POWER, Stat.SKILL_POWER_ADD);
	}
}