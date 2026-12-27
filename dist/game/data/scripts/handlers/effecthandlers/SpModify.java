package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class SpModify extends AbstractStatAddEffect
{
	public SpModify(StatSet params)
	{
		super(params, Stat.BONUS_SP);
	}
}
