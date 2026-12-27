package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class PrivateStoreMsgSell extends ServerPacket
{
	private final int _objId;
	private String _storeMsg;
	
	public PrivateStoreMsgSell(Player player)
	{
		_objId = player.getObjectId();
		if ((player.getSellList() != null) || player.isSellingBuffs())
		{
			_storeMsg = player.getSellList().getTitle();
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.PRIVATE_STORE_MSG.writeId(this, buffer);
		buffer.writeInt(_objId);
		buffer.writeString(_storeMsg);
	}
}
