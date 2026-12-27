package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class ShieldDefenceRate extends AbstractStatEffect
{
	public ShieldDefenceRate(StatSet params)
	{
		super(params, Stat.SHIELD_DEFENCE_RATE);
	}
}
