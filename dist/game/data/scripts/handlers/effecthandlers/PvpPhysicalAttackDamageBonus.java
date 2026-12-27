package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvpPhysicalAttackDamageBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalAttackDamageBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_ATTACK_DAMAGE);
	}
}
