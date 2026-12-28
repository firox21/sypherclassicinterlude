package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalAttackRange extends AbstractStatEffect
{
	public PhysicalAttackRange(StatSet params)
	{
		super(params, Stat.PHYSICAL_ATTACK_RANGE);
	}
}
