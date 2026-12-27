package org.emrgcore.gameserver.network.serverpackets.compound;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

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
