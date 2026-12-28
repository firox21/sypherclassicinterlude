package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class WeightLimit extends AbstractStatEffect
{
	public WeightLimit(StatSet params)
	{
		super(params, Stat.WEIGHT_LIMIT);
	}
}
