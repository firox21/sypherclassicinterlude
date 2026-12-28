package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.MatchingRoomManager;
import org.syphercore.gameserver.model.actor.Player;

public class RequestExitPartyMatchingWaitingRoom extends ClientPacket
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
		
		MatchingRoomManager.getInstance().removeFromWaitingList(player);
	}
}