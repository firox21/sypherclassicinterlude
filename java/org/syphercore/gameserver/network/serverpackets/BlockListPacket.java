package org.syphercore.gameserver.network.serverpackets;

import java.util.Set;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.data.sql.CharInfoTable;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class BlockListPacket extends ServerPacket
{
	private final Set<Integer> _playerIds;
	
	public BlockListPacket(Set<Integer> playerIds)
	{
		_playerIds = playerIds;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.BLOCK_LIST.writeId(this, buffer);
		buffer.writeInt(_playerIds.size());
		for (int playerId : _playerIds)
		{
			buffer.writeString(CharInfoTable.getInstance().getNameById(playerId));
			buffer.writeString(""); // memo ?
		}
	}
}
