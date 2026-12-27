package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class WeightLimit extends AbstractStatEffect
{
	public WeightLimit(StatSet params)
	{
		super(params, Stat.WEIGHT_LIMIT);
	}
}
