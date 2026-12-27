package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class ExNevitAdventTimeChange extends ServerPacket
{
	private final boolean _paused;
	private final int _time;
	
	public ExNevitAdventTimeChange(int time)
	{
		_time = time > 240000 ? 240000 : time;
		_paused = _time < 1;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_GET_CRYSTALIZING_ESTIMATION.writeId(this, buffer);
		// state 0 - pause 1 - started
		buffer.writeByte(!_paused);
		// left time in ms max is 16000 its 4m and state is automatically changed to quit
		buffer.writeInt(_time);
	}
}
