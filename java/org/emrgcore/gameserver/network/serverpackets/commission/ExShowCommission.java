package org.emrgcore.gameserver.network.serverpackets.commission;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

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
