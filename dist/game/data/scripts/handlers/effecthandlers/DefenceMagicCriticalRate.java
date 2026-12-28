package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DefenceMagicCriticalRate extends AbstractStatEffect
{
	public DefenceMagicCriticalRate(StatSet params)
	{
		super(params, Stat.DEFENCE_MAGIC_CRITICAL_RATE, Stat.DEFENCE_MAGIC_CRITICAL_RATE_ADD);
	}
}
