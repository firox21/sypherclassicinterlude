package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PvpPhysicalAttackDefenceBonus extends AbstractStatPercentEffect
{
	public PvpPhysicalAttackDefenceBonus(StatSet params)
	{
		super(params, Stat.PVP_PHYSICAL_ATTACK_DEFENCE);
	}
}
