package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class FocusEnergy extends AbstractStatAddEffect
{
	public FocusEnergy(StatSet params)
	{
		super(params, Stat.MAX_MOMENTUM);
	}
}
