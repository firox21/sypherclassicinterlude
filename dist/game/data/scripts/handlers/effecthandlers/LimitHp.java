package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class LimitHp extends AbstractStatEffect
{
	public LimitHp(StatSet params)
	{
		super(params, Stat.MAX_RECOVERABLE_HP);
	}
}
