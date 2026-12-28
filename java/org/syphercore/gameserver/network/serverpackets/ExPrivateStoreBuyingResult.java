package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExPrivateStoreBuyingResult extends ServerPacket
{
	private final int _objectId;
	private final long _count;
	private final String _seller;
	
	public ExPrivateStoreBuyingResult(int objectId, long count, String seller)
	{
		_objectId = objectId;
		_count = count;
		_seller = seller;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PRIVATE_STORE_BUYING_RESULT.writeId(this, buffer);
		buffer.writeInt(_objectId);
		buffer.writeLong(_count);
		buffer.writeString(_seller);
	}
}