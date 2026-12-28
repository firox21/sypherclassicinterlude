package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.sevensigns.SevenSigns;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 * Changes the sky color depending on the outcome of the Seven Signs competition.
 */
public class SSQInfo extends ServerPacket
{
	private int _state = 0;
	
	public SSQInfo()
	{
		_state = SevenSigns.getInstance().getSkyState();
	}
	
	public SSQInfo(int state)
	{
		_state = state;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SSQ_INFO.writeId(this, buffer);
		buffer.writeShort(256 + _state);
	}
}
