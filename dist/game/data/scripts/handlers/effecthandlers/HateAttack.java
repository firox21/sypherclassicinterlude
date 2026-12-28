package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class HateAttack extends AbstractStatPercentEffect
{
	public HateAttack(StatSet params)
	{
		super(params, Stat.HATE_ATTACK);
	}
}
