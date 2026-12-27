package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class AcquireSkillDone extends ServerPacket
{
	public static final AcquireSkillDone STATIC_PACKET = new AcquireSkillDone();
	
	public AcquireSkillDone()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.ACQUIRE_SKILL_DONE.writeId(this, buffer);
	}
}