package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvePhysicalAttackDamageBonus extends AbstractStatPercentEffect
{
	public PvePhysicalAttackDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_ATTACK_DAMAGE);
	}
}
