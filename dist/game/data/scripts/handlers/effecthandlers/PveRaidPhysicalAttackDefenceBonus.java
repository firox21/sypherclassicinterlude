package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PveRaidPhysicalAttackDefenceBonus extends AbstractStatPercentEffect
{
	public PveRaidPhysicalAttackDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_PHYSICAL_ATTACK_DEFENCE);
	}
}
