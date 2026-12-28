package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ExPutEnchantSupportItemResult extends ServerPacket
{
	private final int _result;
	
	public ExPutEnchantSupportItemResult(int result)
	{
		_result = result;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PUT_ENCHANT_SUPPORT_ITEM_RESULT.writeId(this, buffer);
		buffer.writeInt(_result);
	}
}
