package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.instance.Door;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class DoorInfo extends ServerPacket
{
	private final Door _door;
	
	public DoorInfo(Door door)
	{
		_door = door;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.DOOR_INFO.writeId(this, buffer);
		buffer.writeInt(_door.getObjectId());
		buffer.writeInt(_door.getId());
	}
}
