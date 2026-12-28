package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class BonusDropAmount extends AbstractStatPercentEffect
{
	public BonusDropAmount(StatSet params)
	{
		super(params, Stat.BONUS_DROP_AMOUNT);
	}
}
