package org.syphercore.gameserver.network.serverpackets;

import java.util.Map;
import java.util.Map.Entry;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PackageToList extends ServerPacket
{
	private final Map<Integer, String> _players;
	
	public PackageToList(Map<Integer, String> chars)
	{
		_players = chars;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PACKAGE_TO_LIST.writeId(this, buffer);
		buffer.writeInt(_players.size());
		for (Entry<Integer, String> entry : _players.entrySet())
		{
			buffer.writeInt(entry.getKey());
			buffer.writeString(entry.getValue());
		}
	}
}
