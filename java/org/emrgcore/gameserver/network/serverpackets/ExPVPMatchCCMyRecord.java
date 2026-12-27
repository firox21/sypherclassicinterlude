package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExPVPMatchCCMyRecord extends ServerPacket
{
	private final int _points;
	
	public ExPVPMatchCCMyRecord(int points)
	{
		_points = points;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_PVP_MATCH_CCMY_RECORD.writeId(this, buffer);
		buffer.writeInt(_points);
	}
}
