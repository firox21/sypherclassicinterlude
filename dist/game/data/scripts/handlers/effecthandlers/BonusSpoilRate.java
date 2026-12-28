package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class BonusSpoilRate extends AbstractStatPercentEffect
{
	public BonusSpoilRate(StatSet params)
	{
		super(params, Stat.BONUS_SPOIL_RATE);
	}
}
