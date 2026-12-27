package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class BonusDropAdena extends AbstractStatPercentEffect
{
	public BonusDropAdena(StatSet params)
	{
		super(params, Stat.BONUS_DROP_ADENA);
	}
}
