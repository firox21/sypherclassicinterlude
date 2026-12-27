package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class FocusEnergy extends AbstractStatAddEffect
{
	public FocusEnergy(StatSet params)
	{
		super(params, Stat.MAX_MOMENTUM);
	}
}
