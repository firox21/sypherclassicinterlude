package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExMultiSellResult extends ServerPacket
{
	private final int _success;
	private final int _type;
	private final int _count;
	
	public ExMultiSellResult(int success, int type, int count)
	{
		_success = success;
		_type = type;
		_count = count;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MULTISELL_RESULT.writeId(this, buffer);
		buffer.writeByte(_success);
		buffer.writeInt(_type);
		buffer.writeInt(_count);
	}
}