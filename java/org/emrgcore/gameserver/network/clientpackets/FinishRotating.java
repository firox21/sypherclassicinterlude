package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.Config;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.StopRotation;

public class FinishRotating extends ClientPacket
{
	private int _degree;
	
	@Override
	protected void readImpl()
	{
		_degree = readInt();
		readInt(); // Unknown.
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
			player.getAirShip().setHeading(_degree);
			player.getAirShip().broadcastPacket(new StopRotation(player.getAirShip().getObjectId(), _degree, 0));
		}
		else
		{
			player.setHeading(_degree);
			player.broadcastPacket(new StopRotation(player.getObjectId(), _degree, 0));
		}
	}
}
