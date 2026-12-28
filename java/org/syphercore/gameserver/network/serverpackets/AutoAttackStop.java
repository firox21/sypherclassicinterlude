package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class AutoAttackStop extends ServerPacket
{
	private final int _targetObjId;
	
	/**
	 * @param targetObjId
	 */
	public AutoAttackStop(int targetObjId)
	{
		_targetObjId = targetObjId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.AUTO_ATTACK_STOP.writeId(this, buffer);
		buffer.writeInt(_targetObjId);
	}
	
	@Override
	public boolean canBeDropped(GameClient client)
	{
		return true;
	}
}
