package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class HateAttack extends AbstractStatPercentEffect
{
	public HateAttack(StatSet params)
	{
		super(params, Stat.HATE_ATTACK);
	}
}
