package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.AllyCrest;

public class RequestAllyCrest extends ClientPacket
{
	private int _crestId;
	
	@Override
	protected void readImpl()
	{
		_crestId = readInt();
		readInt(); // Ally ID
		readInt(); // Server ID
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new AllyCrest(_crestId));
	}
}
