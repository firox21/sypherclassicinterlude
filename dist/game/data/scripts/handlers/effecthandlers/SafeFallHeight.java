package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class SafeFallHeight extends AbstractStatEffect
{
	public SafeFallHeight(StatSet params)
	{
		super(params, Stat.FALL);
	}
}
