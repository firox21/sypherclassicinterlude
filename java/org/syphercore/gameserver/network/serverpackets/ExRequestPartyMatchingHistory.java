package org.syphercore.gameserver.network.serverpackets;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.ServerPackets;

public class ExRequestPartyMatchingHistory extends ServerPacket
{
	private static final String GET_HISTORY = "SELECT title, leader FROM party_matching_history ORDER BY id DESC LIMIT 100";
	
	public ExRequestPartyMatchingHistory()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PARTY_MATCHING_ROOM_HISTORY.writeId(this, buffer);
		buffer.writeInt(100); // Maximum size according to retail.
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(GET_HISTORY);
			ResultSet rset = statement.executeQuery())
		{
			while (rset.next())
			{
				buffer.writeString(rset.getString("title"));
				buffer.writeString(rset.getString("leader"));
			}
		}
		catch (Exception e)
		{
			PacketLogger.warning("ExRequestPartyMatchingHistory: Could not load data: " + e.getMessage());
		}
	}
}
