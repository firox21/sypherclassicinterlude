package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExMPCCPartyInfoUpdate extends ServerPacket
{
	private final int _mode;
	private final int _LeaderOID;
	private final int _memberCount;
	private final String _name;
	
	/**
	 * @param party
	 * @param mode 0 = Remove, 1 = Add
	 */
	public ExMPCCPartyInfoUpdate(Party party, int mode)
	{
		_name = party.getLeader().getName();
		_LeaderOID = party.getLeaderObjectId();
		_memberCount = party.getMemberCount();
		_mode = mode;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_MPCCPARTY_INFO_UPDATE.writeId(this, buffer);
		buffer.writeString(_name);
		buffer.writeInt(_LeaderOID);
		buffer.writeInt(_memberCount);
		buffer.writeInt(_mode); // mode 0 = Remove Party, 1 = AddParty, maybe more...
	}
}
