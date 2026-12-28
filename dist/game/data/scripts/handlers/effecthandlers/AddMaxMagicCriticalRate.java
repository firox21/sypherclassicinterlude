package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AddMaxMagicCriticalRate extends AbstractStatEffect
{
	public AddMaxMagicCriticalRate(StatSet params)
	{
		super(params, Stat.ADD_MAX_MAGIC_CRITICAL_RATE);
	}
}
