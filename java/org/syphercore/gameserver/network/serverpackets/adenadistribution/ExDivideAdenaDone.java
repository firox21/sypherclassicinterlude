package org.syphercore.gameserver.network.serverpackets.adenadistribution;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExDivideAdenaDone extends ServerPacket
{
	private final boolean _isPartyLeader;
	private final boolean _isCCLeader;
	private final long _adenaCount;
	private final long _distributedAdenaCount;
	private final int _memberCount;
	private final String _distributorName;
	
	public ExDivideAdenaDone(boolean isPartyLeader, boolean isCCLeader, long adenaCount, long distributedAdenaCount, int memberCount, String distributorName)
	{
		_isPartyLeader = isPartyLeader;
		_isCCLeader = isCCLeader;
		_adenaCount = adenaCount;
		_distributedAdenaCount = distributedAdenaCount;
		_memberCount = memberCount;
		_distributorName = distributorName;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_DIVIDE_ADENA_DONE.writeId(this, buffer);
		buffer.writeByte(_isPartyLeader);
		buffer.writeByte(_isCCLeader);
		buffer.writeInt(_memberCount);
		buffer.writeLong(_distributedAdenaCount);
		buffer.writeLong(_adenaCount);
		buffer.writeString(_distributorName);
	}
}
