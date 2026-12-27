package handlers.effecthandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.stats.Stat;

public class WorldChatPoints extends AbstractStatEffect
{
	public WorldChatPoints(StatSet params)
	{
		super(params, Stat.WORLD_CHAT_POINTS);
	}
}
