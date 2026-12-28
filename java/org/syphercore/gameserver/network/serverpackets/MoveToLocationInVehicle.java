package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class MoveToLocationInVehicle extends ServerPacket
{
	private final int _objectId;
	private final int _boatId;
	private final Location _destination;
	private final Location _origin;
	
	/**
	 * @param player
	 * @param destination
	 * @param origin
	 */
	public MoveToLocationInVehicle(Player player, Location destination, Location origin)
	{
		_objectId = player.getObjectId();
		_boatId = player.getBoat().getObjectId();
		_destination = destination;
		_origin = origin;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.MOVE_TO_LOCATION_IN_VEHICLE.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_boatId);
		buffer.writeInt(_destination.getX());
		buffer.writeInt(_destination.getY());
		buffer.writeInt(_destination.getZ());
		buffer.writeInt(_origin.getX());
		buffer.writeInt(_origin.getY());
		buffer.writeInt(_origin.getZ());
	}
}
