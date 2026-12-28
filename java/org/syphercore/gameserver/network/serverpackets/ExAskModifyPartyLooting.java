package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.enums.PartyDistributionType;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExAskModifyPartyLooting extends ServerPacket
{
	private final String _requestor;
	private final PartyDistributionType _partyDistributionType;
	
	public ExAskModifyPartyLooting(String name, PartyDistributionType partyDistributionType)
	{
		_requestor = name;
		_partyDistributionType = partyDistributionType;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ASK_MODIFY_PARTY_LOOTING.writeId(this, buffer);
		buffer.writeString(_requestor);
		buffer.writeInt(_partyDistributionType.getId());
	}
}
