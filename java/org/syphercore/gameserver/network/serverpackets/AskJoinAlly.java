package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class AskJoinAlly extends ServerPacket
{
	private final String _requestorName;
	private final String _requestorAllyName;
	private final int _requestorObjId;
	
	/**
	 * @param requestorObjId
	 * @param requestorName
	 * @param requestorAllyName
	 */
	public AskJoinAlly(int requestorObjId, String requestorName, String requestorAllyName)
	{
		_requestorName = requestorName;
		_requestorObjId = requestorObjId;
		_requestorAllyName = requestorAllyName;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.ASK_JOIN_ALLIANCE.writeId(this, buffer);
		buffer.writeInt(_requestorObjId);
		buffer.writeString(_requestorAllyName);
		buffer.writeString(null); // TODO: Find me!
		buffer.writeString(_requestorName);
	}
}
