package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.data.xml.ClanHallData;
import org.syphercore.gameserver.model.residences.ClanHall;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowAgitInfo extends ServerPacket
{
	public static final ExShowAgitInfo STATIC_PACKET = new ExShowAgitInfo();
	
	private ExShowAgitInfo()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_AGIT_INFO.writeId(this, buffer);
		final Collection<ClanHall> clanHalls = ClanHallData.getInstance().getClanHalls();
		buffer.writeInt(clanHalls.size());
		clanHalls.forEach(clanHall ->
		{
			buffer.writeInt(clanHall.getResidenceId());
			buffer.writeString(clanHall.getOwnerId() <= 0 ? "" : ClanTable.getInstance().getClan(clanHall.getOwnerId()).getName()); // owner clan name
			buffer.writeString(clanHall.getOwnerId() <= 0 ? "" : ClanTable.getInstance().getClan(clanHall.getOwnerId()).getLeaderName()); // leader name
			buffer.writeInt(clanHall.getType().getClientVal()); // Clan hall type
		});
	}
}
