package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class SummonPoints extends AbstractStatAddEffect
{
	public SummonPoints(StatSet params)
	{
		super(params, Stat.MAX_SUMMON_POINTS);
	}
}
