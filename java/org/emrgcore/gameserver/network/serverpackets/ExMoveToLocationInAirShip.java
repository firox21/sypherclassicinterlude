package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.Location;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
