package org.syphercore.gameserver.network.serverpackets;

import java.util.Collection;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.model.siege.Castle;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.ServerPackets;

public class ExShowCastleInfo extends ServerPacket
{
	public ExShowCastleInfo()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_CASTLE_INFO.writeId(this, buffer);
		final Collection<Castle> castles = CastleManager.getInstance().getCastles();
		buffer.writeInt(castles.size());
		for (Castle castle : castles)
		{
			buffer.writeInt(castle.getResidenceId());
			if (castle.getOwnerId() > 0)
			{
				if (ClanTable.getInstance().getClan(castle.getOwnerId()) != null)
				{
					buffer.writeString(ClanTable.getInstance().getClan(castle.getOwnerId()).getName());
				}
				else
				{
					PacketLogger.warning("Castle owner with no name! Castle: " + castle.getName() + " has an OwnerId = " + castle.getOwnerId() + " who does not have a  name!");
					buffer.writeString("");
				}
			}
			else
			{
				buffer.writeString("");
			}
			buffer.writeInt(castle.getTaxPercent());
			buffer.writeInt((int) (castle.getSiege().getSiegeDate().getTimeInMillis() / 1000));
			buffer.writeByte(castle.getSiege().isInProgress()); // Grand Crusade
			// buffer.writeByte(castle.getSide().ordinal()); // Grand Crusade
		}
	}
}
