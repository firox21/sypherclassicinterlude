package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class MagicalSuccessResistance extends AbstractStatPercentEffect
{
	public MagicalSuccessResistance(StatSet params)
	{
		super(params, Stat.MAGIC_SUCCESS_RES);
	}
}
