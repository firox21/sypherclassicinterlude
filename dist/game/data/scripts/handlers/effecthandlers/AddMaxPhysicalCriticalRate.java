package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class AddMaxPhysicalCriticalRate extends AbstractStatEffect
{
	public AddMaxPhysicalCriticalRate(StatSet params)
	{
		super(params, Stat.ADD_MAX_PHYSICAL_CRITICAL_RATE);
	}
}
