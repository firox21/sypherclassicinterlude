package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicalAttack extends AbstractStatEffect
{
	public MagicalAttack(StatSet params)
	{
		super(params, Stat.MAGIC_ATTACK);
		
		if (params.contains("power"))
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " should use amount instead of power.");
		}
	}
}
