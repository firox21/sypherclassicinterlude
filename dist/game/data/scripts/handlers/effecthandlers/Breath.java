package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class Breath extends AbstractStatEffect
{
	public Breath(StatSet params)
	{
		super(params, Stat.BREATH);
	}
}
