package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.matching.CommandChannelMatchingRoom;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExMPCCRoomInfo extends ServerPacket
{
	private final CommandChannelMatchingRoom _room;
	
	public ExMPCCRoomInfo(CommandChannelMatchingRoom room)
	{
		_room = room;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MPCC_ROOM_INFO.writeId(this, buffer);
		buffer.writeInt(_room.getId());
		buffer.writeInt(_room.getMaxMembers());
		buffer.writeInt(_room.getMinLevel());
		buffer.writeInt(_room.getMaxLevel());
		buffer.writeInt(_room.getLootType());
		buffer.writeInt(_room.getLocation());
		buffer.writeString(_room.getTitle());
	}
}
