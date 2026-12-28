package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.HennaRemoveList;

public class RequestHennaRemoveList extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		readInt(); // Unknown.
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new HennaRemoveList(player));
	}
}
