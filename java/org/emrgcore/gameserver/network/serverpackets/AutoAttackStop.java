package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
