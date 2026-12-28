package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class DefenceCriticalRate extends AbstractStatEffect
{
	public DefenceCriticalRate(StatSet params)
	{
		super(params, Stat.DEFENCE_CRITICAL_RATE, Stat.DEFENCE_CRITICAL_RATE_ADD);
	}
}
