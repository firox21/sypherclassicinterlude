package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class CraftingCritical extends AbstractStatAddEffect
{
	public CraftingCritical(StatSet params)
	{
		super(params, Stat.CRAFTING_CRITICAL);
	}
}
