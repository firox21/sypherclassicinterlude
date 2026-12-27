package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class BonusDropAmount extends AbstractStatPercentEffect
{
	public BonusDropAmount(StatSet params)
	{
		super(params, Stat.BONUS_DROP_AMOUNT);
	}
}
