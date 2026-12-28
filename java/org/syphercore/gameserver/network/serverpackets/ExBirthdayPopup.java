package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 **/
public class ExBirthdayPopup extends ServerPacket
{
	public static final ExBirthdayPopup STATIC_PACKET = new ExBirthdayPopup();
	
	private ExBirthdayPopup()
	{
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_NOTIFY_BIRTH_DAY.writeId(this, buffer);
	}
}
