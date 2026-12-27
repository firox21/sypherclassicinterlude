package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class DefenceCriticalRate extends AbstractStatEffect
{
	public DefenceCriticalRate(StatSet params)
	{
		super(params, Stat.DEFENCE_CRITICAL_RATE, Stat.DEFENCE_CRITICAL_RATE_ADD);
	}
}
