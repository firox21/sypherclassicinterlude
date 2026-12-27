package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class MpRegen extends AbstractStatEffect
{
	public MpRegen(StatSet params)
	{
		super(params, Stat.REGENERATE_MP_RATE);
	}
}
