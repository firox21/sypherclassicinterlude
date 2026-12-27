package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.AllyCrest;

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
