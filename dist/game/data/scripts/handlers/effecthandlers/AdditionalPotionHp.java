package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AdditionalPotionHp extends AbstractStatAddEffect
{
	public AdditionalPotionHp(StatSet params)
	{
		super(params, Stat.ADDITIONAL_POTION_HP);
	}
}
