package org.syphercore.gameserver.network.serverpackets.adenadistribution;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExDivideAdenaStart extends ServerPacket
{
	public static final ExDivideAdenaStart STATIC_PACKET = new ExDivideAdenaStart();
	
	private ExDivideAdenaStart()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_DIVIDE_ADENA_START.writeId(this, buffer);
	}
}