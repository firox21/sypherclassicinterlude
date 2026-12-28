package org.syphercore.gameserver.network.serverpackets.compound;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExEnchantOneOK extends ServerPacket
{
	public static final ExEnchantOneOK STATIC_PACKET = new ExEnchantOneOK();
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_ONE_OK.writeId(this, buffer);
	}
}
