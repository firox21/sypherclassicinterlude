package org.emrgcore.gameserver.network.serverpackets.attributechange;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

public class ExChangeAttributeOk extends ServerPacket
{
	public static final ExChangeAttributeOk STATIC = new ExChangeAttributeOk();
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CHANGE_ATTRIBUTE_OK.writeId(this, buffer);
	}
}
