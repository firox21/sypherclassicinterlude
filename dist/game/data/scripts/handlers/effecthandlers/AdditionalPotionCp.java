package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AdditionalPotionCp extends AbstractStatAddEffect
{
	public AdditionalPotionCp(StatSet params)
	{
		super(params, Stat.ADDITIONAL_POTION_CP);
	}
}
