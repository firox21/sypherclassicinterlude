package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class CubicMastery extends AbstractStatAddEffect
{
	public CubicMastery(StatSet params)
	{
		super(params, Stat.MAX_CUBIC);
	}
}
