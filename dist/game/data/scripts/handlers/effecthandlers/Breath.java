package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class Breath extends AbstractStatEffect
{
	public Breath(StatSet params)
	{
		super(params, Stat.BREATH);
	}
}
