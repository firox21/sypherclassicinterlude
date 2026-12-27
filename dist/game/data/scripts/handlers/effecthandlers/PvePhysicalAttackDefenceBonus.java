package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvePhysicalAttackDefenceBonus extends AbstractStatPercentEffect
{
	public PvePhysicalAttackDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_ATTACK_DEFENCE);
	}
}
