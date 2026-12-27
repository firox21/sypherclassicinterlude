package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.data.sql.ClanTable;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.model.clan.Clan.SubPledge;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
