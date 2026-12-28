package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class TutorialEnableClientEvent extends ServerPacket
{
	private int _eventId = 0;
	
	public TutorialEnableClientEvent(int event)
	{
		_eventId = event;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.TUTORIAL_ENABLE_CLIENT_EVENT.writeId(this, buffer);
		buffer.writeInt(_eventId);
	}
}
