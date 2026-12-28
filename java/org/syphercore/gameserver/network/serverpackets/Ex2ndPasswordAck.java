package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class Ex2ndPasswordAck extends ServerPacket
{
	// TODO: Enum
	public static final int SUCCESS = 0;
	public static final int WRONG_PATTERN = 1;
	
	private final int _status;
	private final int _response;
	
	public Ex2ndPasswordAck(int status, int response)
	{
		_status = status;
		_response = response;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_2ND_PASSWORD_ACK.writeId(this, buffer);
		buffer.writeByte(_status);
		buffer.writeInt(_response == WRONG_PATTERN);
		buffer.writeInt(0);
	}
}
