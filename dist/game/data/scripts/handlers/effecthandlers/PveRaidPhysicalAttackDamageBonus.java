package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class PveRaidPhysicalAttackDamageBonus extends AbstractStatPercentEffect
{
	public PveRaidPhysicalAttackDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_RAID_PHYSICAL_ATTACK_DAMAGE);
	}
}
