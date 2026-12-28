package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.Config;
import org.syphercore.gameserver.instancemanager.FishingChampionshipManager;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Format: (ch) just a trigger
 */
public class RequestExFishRanking extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (Config.ALT_FISH_CHAMPIONSHIP_ENABLED)
		{
			FishingChampionshipManager.getInstance().showMidResult(player);
		}
	}
}