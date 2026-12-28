package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class VitalityPointsRate extends AbstractStatPercentEffect
{
	public VitalityPointsRate(StatSet params)
	{
		super(params, Stat.VITALITY_CONSUME_RATE);
	}
}
