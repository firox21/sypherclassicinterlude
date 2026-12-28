package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicAccuracy extends AbstractStatEffect
{
	public MagicAccuracy(StatSet params)
	{
		super(params, Stat.ACCURACY_MAGIC);
	}
}
