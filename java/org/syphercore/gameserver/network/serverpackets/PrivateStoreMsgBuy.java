package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class PrivateStoreMsgBuy extends ServerPacket
{
	private final int _objId;
	private String _storeMsg;
	
	public PrivateStoreMsgBuy(Player player)
	{
		_objId = player.getObjectId();
		if (player.getBuyList() != null)
		{
			_storeMsg = player.getBuyList().getTitle();
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PRIVATE_STORE_BUY_MSG.writeId(this, buffer);
		buffer.writeInt(_objId);
		buffer.writeString(_storeMsg);
	}
}
