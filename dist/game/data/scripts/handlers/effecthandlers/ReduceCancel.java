package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class ReduceCancel extends AbstractStatEffect
{
	public ReduceCancel(StatSet params)
	{
		super(params, Stat.ATTACK_CANCEL);
	}
}
