package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class CubicMastery extends AbstractStatAddEffect
{
	public CubicMastery(StatSet params)
	{
		super(params, Stat.MAX_CUBIC);
	}
}
