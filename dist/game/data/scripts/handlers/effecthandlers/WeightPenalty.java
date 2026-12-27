package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class WeightPenalty extends AbstractStatAddEffect
{
	public WeightPenalty(StatSet params)
	{
		super(params, Stat.WEIGHT_PENALTY);
	}
}
