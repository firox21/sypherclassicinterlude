package org.emrgcore.gameserver.ai;

import org.emrgcore.gameserver.model.actor.instance.Shuttle;
import org.emrgcore.gameserver.network.serverpackets.shuttle.ExShuttleMove;

public class ShuttleAI extends VehicleAI
{
	public ShuttleAI(Shuttle shuttle)
	{
		super(shuttle);
	}
	
	@Override
	public void moveTo(int x, int y, int z)
	{
		if (!_actor.isMovementDisabled())
		{
			_clientMoving = true;
			_actor.moveToLocation(x, y, z, 0);
			_actor.broadcastPacket(new ExShuttleMove(getActor(), x, y, z));
		}
	}
	
	@Override
	public Shuttle getActor()
	{
		return (Shuttle) _actor;
	}
}
