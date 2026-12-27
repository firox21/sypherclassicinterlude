package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class HpLimit extends AbstractStatEffect
{
	public HpLimit(StatSet params)
	{
		super(params, Stat.HP_LIMIT);
	}
}
