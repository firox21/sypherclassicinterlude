package handlers.effecthandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.stats.Stat;

public class WorldChatPoints extends AbstractStatEffect
{
	public WorldChatPoints(StatSet params)
	{
		super(params, Stat.WORLD_CHAT_POINTS);
	}
}
