package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;

public class RequestPrivateStoreManageSell extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		// TODO: implement me properly
		// readInt();
		// readLong();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// Player shouldn't be able to set stores if he/she is alike dead (dead or fake death)
		if (player.isAlikeDead() || player.isInOlympiadMode())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
		}
	}
}
