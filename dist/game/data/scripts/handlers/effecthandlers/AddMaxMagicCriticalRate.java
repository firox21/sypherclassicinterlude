package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class AddMaxMagicCriticalRate extends AbstractStatEffect
{
	public AddMaxMagicCriticalRate(StatSet params)
	{
		super(params, Stat.ADD_MAX_MAGIC_CRITICAL_RATE);
	}
}
