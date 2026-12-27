package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class DefenceMagicCriticalRate extends AbstractStatEffect
{
	public DefenceMagicCriticalRate(StatSet params)
	{
		super(params, Stat.DEFENCE_MAGIC_CRITICAL_RATE, Stat.DEFENCE_MAGIC_CRITICAL_RATE_ADD);
	}
}
