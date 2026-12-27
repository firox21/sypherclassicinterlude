package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class VitalityExpRate extends AbstractStatPercentEffect
{
	public VitalityExpRate(StatSet params)
	{
		super(params, Stat.VITALITY_EXP_RATE);
	}
}
