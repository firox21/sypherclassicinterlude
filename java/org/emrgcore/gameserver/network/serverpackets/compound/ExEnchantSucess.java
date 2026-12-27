package org.emrgcore.gameserver.network.serverpackets.compound;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExEnchantSucess extends ServerPacket
{
	private final int _itemId;
	
	public ExEnchantSucess(int itemId)
	{
		_itemId = itemId;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_SUCESS.writeId(this, buffer);
		buffer.writeInt(_itemId);
	}
}
