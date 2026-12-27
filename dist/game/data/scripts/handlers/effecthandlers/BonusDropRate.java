package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class BonusDropRate extends AbstractStatPercentEffect
{
	public BonusDropRate(StatSet params)
	{
		super(params, Stat.BONUS_DROP_RATE);
	}
}
