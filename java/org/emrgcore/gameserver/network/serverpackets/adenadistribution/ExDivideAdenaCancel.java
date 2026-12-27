package org.emrgcore.gameserver.network.serverpackets.adenadistribution;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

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
