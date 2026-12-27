package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
