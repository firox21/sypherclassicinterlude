package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExMPCCShowPartyMemberInfo extends ServerPacket
{
	private final Party _party;
	
	public ExMPCCShowPartyMemberInfo(Party party)
	{
		_party = party;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MPCCSHOW_PARTY_MEMBER_INFO.writeId(this, buffer);
		buffer.writeInt(_party.getMemberCount());
		for (Player pc : _party.getMembers())
		{
			buffer.writeString(pc.getName());
			buffer.writeInt(pc.getObjectId());
			buffer.writeInt(pc.getClassId().getId());
		}
	}
}
