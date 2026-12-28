package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class ExpModify extends AbstractStatAddEffect
{
	public ExpModify(StatSet params)
	{
		super(params, Stat.BONUS_EXP);
	}
}
