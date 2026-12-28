package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PveMagicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PveMagicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_MAGICAL_SKILL_DEFENCE);
	}
}
