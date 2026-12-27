package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Summon;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExPartyPetWindowDelete extends ServerPacket
{
	private final Summon _summon;
	
	public ExPartyPetWindowDelete(Summon summon)
	{
		_summon = summon;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PARTY_PET_WINDOW_DELETE.writeId(this, buffer);
		buffer.writeInt(_summon.getObjectId());
		buffer.writeByte(_summon.getSummonType());
		buffer.writeInt(_summon.getOwner().getObjectId());
	}
}
