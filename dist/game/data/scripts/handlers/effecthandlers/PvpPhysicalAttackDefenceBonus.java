package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PvpPhysicalAttackDefenceBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalAttackDefenceBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_ATTACK_DEFENCE);
	}
}
