package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class BonusDropRate extends AbstractStatPercentEffect
{
	public BonusDropRate(StatSet params)
	{
		super(params, Stat.BONUS_DROP_RATE);
	}
}
