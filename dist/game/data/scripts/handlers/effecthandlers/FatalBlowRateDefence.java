package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class FatalBlowRateDefence extends AbstractStatEffect
{
	public FatalBlowRateDefence(StatSet params)
	{
		super(params, Stat.BLOW_RATE_DEFENCE);
	}
}