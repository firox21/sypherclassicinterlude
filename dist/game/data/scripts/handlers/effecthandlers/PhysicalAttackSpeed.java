package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalAttackSpeed extends AbstractStatEffect
{
	public PhysicalAttackSpeed(StatSet params)
	{
		super(params, Stat.PHYSICAL_ATTACK_SPEED);
	}
}
