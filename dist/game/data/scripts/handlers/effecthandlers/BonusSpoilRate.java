package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class BonusSpoilRate extends AbstractStatPercentEffect
{
	public BonusSpoilRate(StatSet params)
	{
		super(params, Stat.BONUS_SPOIL_RATE);
	}
}
