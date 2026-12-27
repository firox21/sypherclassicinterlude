package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class CraftRate extends AbstractStatAddEffect
{
	public CraftRate(StatSet params)
	{
		super(params, Stat.CRAFT_RATE);
	}
}
