package org.syphercore.gameserver.network.serverpackets.commission;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExCloseCommission extends ServerPacket
{
	public static final ExCloseCommission STATIC_PACKET = new ExCloseCommission();
	
	public ExCloseCommission()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CLOSE_COMMISSION.writeId(this, buffer);
	}
}
