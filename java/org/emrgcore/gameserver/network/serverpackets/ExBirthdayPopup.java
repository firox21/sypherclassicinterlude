package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
