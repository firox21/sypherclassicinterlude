package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class PhysicalAttack extends AbstractConditionalHpEffect
{
	public PhysicalAttack(StatSet params)
	{
		super(params, Stat.PHYSICAL_ATTACK);
		
		if (params.contains("power"))
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " should use amount instead of power.");
		}
	}
}
