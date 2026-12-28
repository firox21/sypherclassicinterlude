package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MpRegen extends AbstractStatEffect
{
	public MpRegen(StatSet params)
	{
		super(params, Stat.REGENERATE_MP_RATE);
	}
}
