package org.syphercore.gameserver.network.clientpackets.shuttle;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;

public class RequestShuttleGetOff extends ClientPacket
{
	private int _x;
	private int _y;
	private int _z;
	
	@Override
	protected void readImpl()
	{
		readInt(); // charId
		_x = readInt();
		_y = readInt();
		_z = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.getShuttle() != null)
		{
			player.getShuttle().removePassenger(player, _x, _y, _z);
		}
	}
}
