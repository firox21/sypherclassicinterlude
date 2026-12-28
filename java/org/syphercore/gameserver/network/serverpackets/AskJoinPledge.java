package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class AskJoinPledge extends ServerPacket
{
	private final Player _requestor;
	private final int _pledgeType;
	private final String _pledgeName;
	
	public AskJoinPledge(Player requestor, int pledgeType, String pledgeName)
	{
		_requestor = requestor;
		_pledgeType = pledgeType;
		_pledgeName = pledgeName;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.ASK_JOIN_PLEDGE.writeId(this, buffer);
		buffer.writeInt(_requestor.getObjectId());
		buffer.writeString(_requestor.getName());
		buffer.writeString(_pledgeName);
		if (_pledgeType != 0)
		{
			buffer.writeInt(_pledgeType);
		}
	}
}
