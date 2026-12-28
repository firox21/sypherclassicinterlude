package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class FatalBlowRate extends AbstractStatEffect
{
	public FatalBlowRate(StatSet params)
	{
		super(params, Stat.BLOW_RATE);
	}
}