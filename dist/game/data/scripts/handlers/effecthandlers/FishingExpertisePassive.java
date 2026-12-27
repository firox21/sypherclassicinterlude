package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class FishingExpertisePassive extends AbstractStatEffect
{
	public FishingExpertisePassive(StatSet params)
	{
		super(params, Stat.FISHING_EXPERTISE);
	}
}