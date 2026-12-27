package org.emrgcore.gameserver.network.serverpackets.compound;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExEnchantTwoRemoveFail extends ServerPacket
{
	public static final ExEnchantTwoRemoveFail STATIC_PACKET = new ExEnchantTwoRemoveFail();
	
	private ExEnchantTwoRemoveFail()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_ENCHANT_TWO_REMOVE_FAIL.writeId(this, buffer);
	}
}
