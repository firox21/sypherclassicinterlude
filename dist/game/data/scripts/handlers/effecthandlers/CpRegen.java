package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class CpRegen extends AbstractStatEffect
{
	public CpRegen(StatSet params)
	{
		super(params, Stat.REGENERATE_CP_RATE);
	}
}
