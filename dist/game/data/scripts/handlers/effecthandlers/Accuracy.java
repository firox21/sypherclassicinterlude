package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class Accuracy extends AbstractStatEffect
{
	public Accuracy(StatSet params)
	{
		super(params, Stat.ACCURACY_COMBAT);
	}
}
