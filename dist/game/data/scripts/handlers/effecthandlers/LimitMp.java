package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class LimitMp extends AbstractStatEffect
{
	public LimitMp(StatSet params)
	{
		super(params, Stat.MAX_RECOVERABLE_MP);
	}
}
