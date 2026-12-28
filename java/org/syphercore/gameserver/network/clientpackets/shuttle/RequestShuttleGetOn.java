package org.syphercore.gameserver.network.clientpackets.shuttle;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Shuttle;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;

public class RequestShuttleGetOn extends ClientPacket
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
		
		// TODO: better way?
		for (Shuttle shuttle : World.getInstance().getVisibleObjects(player, Shuttle.class))
		{
			if (shuttle.calculateDistance3D(player) < 1000)
			{
				shuttle.addPassenger(player);
				player.getInVehiclePosition().setXYZ(_x, _y, _z);
				break;
			}
			PacketLogger.info(getClass().getSimpleName() + ": range between char and shuttle: " + shuttle.calculateDistance3D(player));
		}
	}
}
