package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class VehicleCheckLocation extends ServerPacket
{
	private final Creature _boat;
	
	public VehicleCheckLocation(Creature boat)
	{
		_boat = boat;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.VEHICLE_CHECK_LOCATION.writeId(this, buffer);
		buffer.writeInt(_boat.getObjectId());
		buffer.writeInt(_boat.getX());
		buffer.writeInt(_boat.getY());
		buffer.writeInt(_boat.getZ());
		buffer.writeInt(_boat.getHeading());
	}
}
