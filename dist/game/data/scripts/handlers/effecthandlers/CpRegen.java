package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class CpRegen extends AbstractStatEffect
{
	public CpRegen(StatSet params)
	{
		super(params, Stat.REGENERATE_CP_RATE);
	}
}
