package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class HpLimit extends AbstractStatEffect
{
	public HpLimit(StatSet params)
	{
		super(params, Stat.HP_LIMIT);
	}
}
