package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class LimitCp extends AbstractStatEffect
{
	public LimitCp(StatSet params)
	{
		super(params, Stat.MAX_RECOVERABLE_CP);
	}
}
