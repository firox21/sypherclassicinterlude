package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class HitNumber extends AbstractStatEffect
{
	public HitNumber(StatSet params)
	{
		super(params, Stat.ATTACK_COUNT_MAX);
	}
}
