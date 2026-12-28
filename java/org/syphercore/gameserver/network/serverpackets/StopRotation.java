package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class StopRotation extends ServerPacket
{
	private final int _objectId;
	private final int _degree;
	private final int _speed;
	
	public StopRotation(int objectId, int degree, int speed)
	{
		_objectId = objectId;
		_degree = degree;
		_speed = speed;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.FINISH_ROTATING.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_degree);
		buffer.writeInt(_speed);
		buffer.writeInt(0); // ?
	}
}
