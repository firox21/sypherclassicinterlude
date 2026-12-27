package org.emrgcore.gameserver.network.serverpackets.commission;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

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
