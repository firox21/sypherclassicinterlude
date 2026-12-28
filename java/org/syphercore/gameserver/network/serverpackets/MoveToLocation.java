package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class MoveToLocation extends ServerPacket
{
	private final int _objectId;
	private final int _x;
	private final int _y;
	private final int _z;
	private final int _xDst;
	private final int _yDst;
	private final int _zDst;
	
	public MoveToLocation(Creature creature)
	{
		_objectId = creature.getObjectId();
		_x = creature.getX();
		_y = creature.getY();
		_z = creature.getZ();
		_xDst = creature.getXdestination();
		_yDst = creature.getYdestination();
		_zDst = creature.getZdestination();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.MOVE_TO_LOCATION.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_xDst);
		buffer.writeInt(_yDst);
		buffer.writeInt(_zDst);
		buffer.writeInt(_x);
		buffer.writeInt(_y);
		buffer.writeInt(_z);
	}
	
	@Override
	public boolean canBeDropped(GameClient client)
	{
		return true;
	}
}
