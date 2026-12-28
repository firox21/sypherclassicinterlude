package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class SpModify extends AbstractStatAddEffect
{
	public SpModify(StatSet params)
	{
		super(params, Stat.BONUS_SP);
	}
}
