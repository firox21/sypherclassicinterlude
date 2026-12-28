package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvpMagicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PvpMagicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVP_MAGICAL_SKILL_DAMAGE);
	}
}
