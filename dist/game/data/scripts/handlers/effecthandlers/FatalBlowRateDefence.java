package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class FatalBlowRateDefence extends AbstractStatEffect
{
	public FatalBlowRateDefence(StatSet params)
	{
		super(params, Stat.BLOW_RATE_DEFENCE);
	}
}