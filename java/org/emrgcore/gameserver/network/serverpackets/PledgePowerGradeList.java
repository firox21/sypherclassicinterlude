package org.emrgcore.gameserver.network.serverpackets;

import java.util.Collection;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.clan.Clan.RankPrivs;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class PledgePowerGradeList extends ServerPacket
{
	private final Collection<RankPrivs> _privs;
	
	public PledgePowerGradeList(Collection<RankPrivs> privs)
	{
		_privs = privs;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PLEDGE_POWER_GRADE_LIST.writeId(this, buffer);
		buffer.writeInt(_privs.size());
		for (RankPrivs temp : _privs)
		{
			buffer.writeInt(temp.getRank());
			buffer.writeInt(temp.getParty());
		}
	}
}
