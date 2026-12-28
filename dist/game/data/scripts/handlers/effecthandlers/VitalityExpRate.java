package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class VitalityExpRate extends AbstractStatPercentEffect
{
	public VitalityExpRate(StatSet params)
	{
		super(params, Stat.VITALITY_EXP_RATE);
	}
}
