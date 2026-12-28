package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.Config;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.serverpackets.StartRotation;

public class StartRotating extends ClientPacket
{
	private int _degree;
	private int _side;
	
	@Override
	protected void readImpl()
	{
		_degree = readInt();
		_side = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		if (!Config.ENABLE_KEYBOARD_MOVEMENT)
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.isInAirShip() && player.getAirShip().isCaptain(player))
		{
			player.getAirShip().broadcastPacket(new StartRotation(player.getAirShip().getObjectId(), _degree, _side, 0));
		}
		else
		{
			player.broadcastPacket(new StartRotation(player.getObjectId(), _degree, _side, 0));
		}
	}
}
