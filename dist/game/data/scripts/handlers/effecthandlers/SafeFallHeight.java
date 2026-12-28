package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class SafeFallHeight extends AbstractStatEffect
{
	public SafeFallHeight(StatSet params)
	{
		super(params, Stat.FALL);
	}
}
