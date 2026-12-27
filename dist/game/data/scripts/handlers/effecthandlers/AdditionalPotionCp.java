package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class AdditionalPotionCp extends AbstractStatAddEffect
{
	public AdditionalPotionCp(StatSet params)
	{
		super(params, Stat.ADDITIONAL_POTION_CP);
	}
}
