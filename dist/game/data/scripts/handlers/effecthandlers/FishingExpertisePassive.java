package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class FishingExpertisePassive extends AbstractStatEffect
{
	public FishingExpertisePassive(StatSet params)
	{
		super(params, Stat.FISHING_EXPERTISE);
	}
}