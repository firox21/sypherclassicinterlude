package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class WeightPenalty extends AbstractStatAddEffect
{
	public WeightPenalty(StatSet params)
	{
		super(params, Stat.WEIGHT_PENALTY);
	}
}
