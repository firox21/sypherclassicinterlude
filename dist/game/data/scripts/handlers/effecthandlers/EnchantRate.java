package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class EnchantRate extends AbstractStatAddEffect
{
	public EnchantRate(StatSet params)
	{
		super(params, Stat.ENCHANT_RATE);
	}
}
