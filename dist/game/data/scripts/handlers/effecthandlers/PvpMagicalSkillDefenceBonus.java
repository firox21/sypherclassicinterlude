package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvpMagicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PvpMagicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVP_MAGICAL_SKILL_DEFENCE);
	}
}
