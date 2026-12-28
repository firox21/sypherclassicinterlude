package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.clan.Clan.SubPledge;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExPledgeRecruitInfo extends ServerPacket
{
	private final Clan _clan;
	
	public ExPledgeRecruitInfo(int clanId)
	{
		_clan = ClanTable.getInstance().getClan(clanId);
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PLEDGE_RECRUIT_INFO.writeId(this, buffer);
		final Collection<SubPledge> subPledges = _clan.getAllSubPledges();
		buffer.writeString(_clan.getName());
		buffer.writeString(_clan.getLeaderName());
		buffer.writeInt(_clan.getLevel());
		buffer.writeInt(_clan.getMembersCount());
		buffer.writeInt(subPledges.size());
		for (SubPledge subPledge : subPledges)
		{
			buffer.writeInt(subPledge.getId());
			buffer.writeString(subPledge.getName());
		}
	}
}
