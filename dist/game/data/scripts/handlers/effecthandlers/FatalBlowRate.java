package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class FatalBlowRate extends AbstractStatEffect
{
	public FatalBlowRate(StatSet params)
	{
		super(params, Stat.BLOW_RATE);
	}
}