package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExPledgeCount extends ServerPacket
{
	private final int _count;
	
	public ExPledgeCount(Clan clan)
	{
		_count = clan.getOnlineMembersCount();
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PLEDGE_COUNT.writeId(this, buffer);
		buffer.writeInt(_count);
	}
}
