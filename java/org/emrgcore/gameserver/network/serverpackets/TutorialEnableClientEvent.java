package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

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
