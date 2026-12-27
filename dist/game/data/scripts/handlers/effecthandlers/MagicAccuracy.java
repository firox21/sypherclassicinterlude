package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MagicAccuracy extends AbstractStatEffect
{
	public MagicAccuracy(StatSet params)
	{
		super(params, Stat.ACCURACY_MAGIC);
	}
}
