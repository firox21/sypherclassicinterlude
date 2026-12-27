package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class ExpModify extends AbstractStatAddEffect
{
	public ExpModify(StatSet params)
	{
		super(params, Stat.BONUS_EXP);
	}
}
