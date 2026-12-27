package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class Accuracy extends AbstractStatEffect
{
	public Accuracy(StatSet params)
	{
		super(params, Stat.ACCURACY_COMBAT);
	}
}
