package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvpPhysicalAttackDamageBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalAttackDamageBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_ATTACK_DAMAGE);
	}
}
