package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class AdditionalPotionMp extends AbstractStatAddEffect
{
	public AdditionalPotionMp(StatSet params)
	{
		super(params, Stat.ADDITIONAL_POTION_MP);
	}
}
