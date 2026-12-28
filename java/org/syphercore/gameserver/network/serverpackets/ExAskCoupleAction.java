package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAskCoupleAction extends ServerPacket
{
	private final int _objectId;
	private final int _actionId;
	
	public ExAskCoupleAction(int charObjId, int social)
	{
		_objectId = charObjId;
		_actionId = social;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ASK_COUPLE_ACTION.writeId(this, buffer);
		buffer.writeInt(_actionId);
		buffer.writeInt(_objectId);
	}
}
