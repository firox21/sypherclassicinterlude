package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AutoAttackDamageBonus extends AbstractStatPercentEffect
{
	public AutoAttackDamageBonus(StatSet params)
	{
		super(params, Stat.AUTO_ATTACK_DAMAGE_BONUS);
	}
}
