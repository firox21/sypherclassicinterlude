package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.instance.Door;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
