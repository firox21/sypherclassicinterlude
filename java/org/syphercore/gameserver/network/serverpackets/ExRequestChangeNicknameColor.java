package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExRequestChangeNicknameColor extends ServerPacket
{
	private final int _itemId;
	
	public ExRequestChangeNicknameColor(int itemId)
	{
		_itemId = itemId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_NICKNAME_NCOLOR.writeId(this, buffer);
		buffer.writeInt(_itemId);
	}
}
