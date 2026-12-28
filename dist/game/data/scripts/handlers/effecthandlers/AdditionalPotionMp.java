package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AdditionalPotionMp extends AbstractStatAddEffect
{
	public AdditionalPotionMp(StatSet params)
	{
		super(params, Stat.ADDITIONAL_POTION_MP);
	}
}
