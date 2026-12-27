package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicCriticalRate extends AbstractStatEffect
{
	public MagicCriticalRate(StatSet params)
	{
		super(params, Stat.MAGIC_CRITICAL_RATE);
	}
}
