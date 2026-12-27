package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvpMagicalSkillDefenceBonus extends AbstractStatPercentEffect
{
	public PvpMagicalSkillDefenceBonus(StatSet params)
	{
		super(params, Stat.PVP_MAGICAL_SKILL_DEFENCE);
	}
}
