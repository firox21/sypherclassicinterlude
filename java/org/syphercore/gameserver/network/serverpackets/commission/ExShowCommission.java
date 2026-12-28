package org.syphercore.gameserver.network.serverpackets.commission;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExShowCommission extends ServerPacket
{
	public static final ExShowCommission STATIC_PACKET = new ExShowCommission();
	
	private ExShowCommission()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_SHOW_COMMISSION.writeId(this, buffer);
		buffer.writeInt(1);
	}
}
