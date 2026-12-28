package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.instance.Door;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class DoorStatusUpdate extends ServerPacket
{
	private final Door _door;
	
	public DoorStatusUpdate(Door door)
	{
		_door = door;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.DOOR_STATUS_UPDATE.writeId(this, buffer);
		buffer.writeInt(_door.getObjectId());
		buffer.writeInt(!_door.isOpen());
		buffer.writeInt(_door.getDamage());
		buffer.writeInt(_door.isEnemy());
		buffer.writeInt(_door.getId());
		buffer.writeInt((int) _door.getCurrentHp());
		buffer.writeInt(_door.getMaxHp());
	}
}