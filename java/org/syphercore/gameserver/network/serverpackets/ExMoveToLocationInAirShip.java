package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExMoveToLocationInAirShip extends ServerPacket
{
	private final int _objectId;
	private final int _airShipId;
	private final Location _destination;
	private final int _heading;
	
	public ExMoveToLocationInAirShip(Player player)
	{
		_objectId = player.getObjectId();
		_airShipId = player.getAirShip().getObjectId();
		_destination = player.getInVehiclePosition();
		_heading = player.getHeading();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MOVE_TO_LOCATION_IN_AIR_SHIP.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_airShipId);
		buffer.writeInt(_destination.getX());
		buffer.writeInt(_destination.getY());
		buffer.writeInt(_destination.getZ());
		buffer.writeInt(_heading);
	}
}
