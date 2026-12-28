package org.syphercore.gameserver.network.serverpackets.sayune;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.SayuneType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.interfaces.ILocational;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExFlyMoveBroadcast extends ServerPacket
{
	private final int _objectId;
	private final int _mapId;
	private final ILocational _currentLoc;
	private final ILocational _targetLoc;
	private final SayuneType _type;
	
	public ExFlyMoveBroadcast(Player player, SayuneType type, int mapId, ILocational targetLoc)
	{
		_objectId = player.getObjectId();
		_type = type;
		_mapId = mapId;
		_currentLoc = player;
		_targetLoc = targetLoc;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_FLY_MOVE_BROADCAST.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_type.ordinal());
		buffer.writeInt(_mapId);
		buffer.writeInt(_targetLoc.getX());
		buffer.writeInt(_targetLoc.getY());
		buffer.writeInt(_targetLoc.getZ());
		buffer.writeInt(0); // ?
		buffer.writeInt(_currentLoc.getX());
		buffer.writeInt(_currentLoc.getY());
		buffer.writeInt(_currentLoc.getZ());
	}
}
