package org.syphercore.gameserver.network.serverpackets.compound;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExEnchantTwoFail extends ServerPacket
{
	public static final ExEnchantTwoFail STATIC_PACKET = new ExEnchantTwoFail();
	
	private ExEnchantTwoFail()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_TWO_FAIL.writeId(this, buffer);
	}
}
