package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.ai.CtrlEvent;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;

public class CannotMoveAnymore extends ClientPacket
{
	private int _x;
	private int _y;
	private int _z;
	private int _heading;
	
	@Override
	protected void readImpl()
	{
		_x = readInt();
		_y = readInt();
		_z = readInt();
		_heading = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (player.getAI() != null)
		{
			player.getAI().notifyEvent(CtrlEvent.EVT_ARRIVED_BLOCKED, new Location(_x, _y, _z, _heading));
		}
	}
}
