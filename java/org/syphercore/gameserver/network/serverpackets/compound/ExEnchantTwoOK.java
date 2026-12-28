package org.syphercore.gameserver.network.serverpackets.compound;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExEnchantTwoOK extends ServerPacket
{
	public static final ExEnchantTwoOK STATIC_PACKET = new ExEnchantTwoOK();
	
	private ExEnchantTwoOK()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_TWO_OK.writeId(this, buffer);
	}
}
