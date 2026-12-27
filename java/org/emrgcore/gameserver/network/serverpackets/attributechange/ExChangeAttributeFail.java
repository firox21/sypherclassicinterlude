package org.emrgcore.gameserver.network.serverpackets.attributechange;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExChangeAttributeFail extends ServerPacket
{
	public static final ExChangeAttributeFail STATIC = new ExChangeAttributeFail();
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_ATTRIBUTE_FAIL.writeId(this, buffer);
	}
}
