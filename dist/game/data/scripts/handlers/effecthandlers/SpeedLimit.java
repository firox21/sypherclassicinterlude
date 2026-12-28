package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class SpeedLimit extends AbstractStatEffect
{
	public SpeedLimit(StatSet params)
	{
		super(params, Stat.SPEED_LIMIT);
	}
}
