package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class SummonPoints extends AbstractStatAddEffect
{
	public SummonPoints(StatSet params)
	{
		super(params, Stat.MAX_SUMMON_POINTS);
	}
}
