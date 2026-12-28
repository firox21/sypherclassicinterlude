package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvePhysicalAttackDefenceBonus extends AbstractStatPercentEffect
{
	public PvePhysicalAttackDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_PHYSICAL_ATTACK_DEFENCE);
	}
}
