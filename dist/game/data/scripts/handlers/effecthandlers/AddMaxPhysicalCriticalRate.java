package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class AddMaxPhysicalCriticalRate extends AbstractStatEffect
{
	public AddMaxPhysicalCriticalRate(StatSet params)
	{
		super(params, Stat.ADD_MAX_PHYSICAL_CRITICAL_RATE);
	}
}
