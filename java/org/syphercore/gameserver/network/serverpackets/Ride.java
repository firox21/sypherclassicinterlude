package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class Ride extends ServerPacket
{
	private final int _objectId;
	private final boolean _mounted;
	private final int _rideType;
	private final int _rideNpcId;
	private final Location _loc;
	
	public Ride(Player player)
	{
		_objectId = player.getObjectId();
		_mounted = player.isMounted();
		_rideType = player.getMountType().ordinal();
		_rideNpcId = player.getMountNpcId() + 1000000;
		_loc = player.getLocation();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.RIDE.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_mounted);
		buffer.writeInt(_rideType);
		buffer.writeInt(_rideNpcId);
		buffer.writeInt(_loc.getX());
		buffer.writeInt(_loc.getY());
		buffer.writeInt(_loc.getZ());
	}
}
