package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class LimitCp extends AbstractStatEffect
{
	public LimitCp(StatSet params)
	{
		super(params, Stat.MAX_RECOVERABLE_CP);
	}
}
