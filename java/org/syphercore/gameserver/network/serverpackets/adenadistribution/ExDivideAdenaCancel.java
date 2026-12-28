package org.syphercore.gameserver.network.serverpackets.adenadistribution;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExDivideAdenaCancel extends ServerPacket
{
	public static final ExDivideAdenaCancel STATIC_PACKET = new ExDivideAdenaCancel();
	
	private ExDivideAdenaCancel()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_DIVIDE_ADENA_CANCEL.writeId(this, buffer);
		buffer.writeByte(0); // TODO: Find me
	}
}
