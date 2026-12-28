package org.syphercore.gameserver.network.serverpackets.attributechange;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExChangeAttributeOk extends ServerPacket
{
	public static final ExChangeAttributeOk STATIC = new ExChangeAttributeOk();
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_ATTRIBUTE_OK.writeId(this, buffer);
	}
}
