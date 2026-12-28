package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PveMagicalSkillDamageBonus extends AbstractStatPercentEffect
{
	public PveMagicalSkillDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_MAGICAL_SKILL_DAMAGE);
	}
}
