package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvePhysicalAttackDamageBonus extends AbstractStatPercentEffect
{
	public PvePhysicalAttackDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_ATTACK_DAMAGE);
	}
}
