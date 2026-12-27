package org.emrgcore.gameserver.network.serverpackets;

import java.util.Set;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.data.sql.CharInfoTable;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
