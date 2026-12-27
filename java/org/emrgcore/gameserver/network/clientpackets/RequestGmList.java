package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.xml.AdminData;
import org.emrgcore.gameserver.model.actor.Player;

/**
 * This class handles RequestGmLista packet triggered by /gmlist command
 */
public class RequestGmList extends ClientPacket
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
		
		AdminData.getInstance().sendListToPlayer(player);
	}
}
