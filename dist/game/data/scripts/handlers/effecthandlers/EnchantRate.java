package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class EnchantRate extends AbstractStatAddEffect
{
	public EnchantRate(StatSet params)
	{
		super(params, Stat.ENCHANT_RATE);
	}
}
