package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class AutoAttackStart extends ServerPacket
{
	private final int _targetObjId;
	
	public AutoAttackStart(int targetId)
	{
		_targetObjId = targetId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.AUTO_ATTACK_START.writeId(this, buffer);
		buffer.writeInt(_targetObjId);
	}
	
	@Override
	public boolean canBeDropped(GameClient client)
	{
		return true;
	}
}
