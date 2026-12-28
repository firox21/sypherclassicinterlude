package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class LimitMp extends AbstractStatEffect
{
	public LimitMp(StatSet params)
	{
		super(params, Stat.MAX_RECOVERABLE_MP);
	}
}
