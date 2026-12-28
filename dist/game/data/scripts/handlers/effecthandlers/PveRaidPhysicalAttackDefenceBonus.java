package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PveRaidPhysicalAttackDefenceBonus extends AbstractStatPercentEffect
{
	public PveRaidPhysicalAttackDefenceBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_PHYSICAL_ATTACK_DEFENCE);
	}
}
