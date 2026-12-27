package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class ShotsBonus extends AbstractStatEffect
{
	public ShotsBonus(StatSet params)
	{
		super(params, Stat.SHOTS_BONUS);
	}
}
