package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class FishingExpSpBonus extends AbstractStatPercentEffect
{
	public FishingExpSpBonus(StatSet params)
	{
		super(params, Stat.FISHING_EXP_SP_BONUS);
	}
}
