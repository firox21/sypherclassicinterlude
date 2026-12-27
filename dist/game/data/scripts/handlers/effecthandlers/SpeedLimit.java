package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class SpeedLimit extends AbstractStatEffect
{
	public SpeedLimit(StatSet params)
	{
		super(params, Stat.SPEED_LIMIT);
	}
}
