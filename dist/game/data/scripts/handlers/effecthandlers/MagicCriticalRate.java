package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicCriticalRate extends AbstractStatEffect
{
	public MagicCriticalRate(StatSet params)
	{
		super(params, Stat.MAGIC_CRITICAL_RATE);
	}
}
