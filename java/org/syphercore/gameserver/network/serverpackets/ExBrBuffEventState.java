package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

/**
 * Eva's Inferno event packet. info params:<br>
 * type (1 - %, 2 - npcId),<br>
 * value (depending on type: for type 1 - % value; for type 2 - 20573-20575),<br>
 * state (0-1), endtime (only when type 2)
 */
public class ExBrBuffEventState extends ServerPacket
{
	private final int _type; // 1 - %, 2 - npcId
	private final int _value; // depending on type: for type 1 - % value; for type 2 - 20573-20575
	private final int _state; // 0-1
	private final int _endtime; // only when type 2 as unix time in seconds from 1970
	
	public ExBrBuffEventState(int type, int value, int state, int endtime)
	{
		_type = type;
		_value = value;
		_state = state;
		_endtime = endtime;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_BR_BUFF_EVENT_STATE.writeId(this, buffer);
		buffer.writeInt(_type);
		buffer.writeInt(_value);
		buffer.writeInt(_state);
		buffer.writeInt(_endtime);
	}
}
