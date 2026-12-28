package org.syphercore.gameserver.network.serverpackets.attributechange;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExChangeAttributeFail extends ServerPacket
{
	public static final ExChangeAttributeFail STATIC = new ExChangeAttributeFail();
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_ATTRIBUTE_FAIL.writeId(this, buffer);
	}
}
