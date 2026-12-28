package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class StartRotation extends ServerPacket
{
	private final int _objectId;
	private final int _degree;
	private final int _side;
	private final int _speed;
	
	public StartRotation(int objectId, int degree, int side, int speed)
	{
		_objectId = objectId;
		_degree = degree;
		_side = side;
		_speed = speed;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.START_ROTATING.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeInt(_degree);
		buffer.writeInt(_side);
		buffer.writeInt(_speed);
	}
}
