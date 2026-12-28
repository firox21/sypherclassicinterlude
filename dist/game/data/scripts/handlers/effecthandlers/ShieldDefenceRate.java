package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class ShieldDefenceRate extends AbstractStatEffect
{
	public ShieldDefenceRate(StatSet params)
	{
		super(params, Stat.SHIELD_DEFENCE_RATE);
	}
}
