package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class CraftingCritical extends AbstractStatAddEffect
{
	public CraftingCritical(StatSet params)
	{
		super(params, Stat.CRAFTING_CRITICAL);
	}
}
