package org.syphercore.gameserver.network.serverpackets.attendance;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExConfirmVipAttendanceCheck extends ServerPacket
{
	boolean _available;
	int _index;
	
	public ExConfirmVipAttendanceCheck(boolean rewardAvailable, int rewardIndex)
	{
		_available = rewardAvailable;
		_index = rewardIndex;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_CONFIRM_VIP_ATTENDANCE_CHECK.writeId(this, buffer);
		buffer.writeByte(_available); // can receive reward today? 1 else 0
		buffer.writeByte(_index); // active reward index
		buffer.writeInt(0);
		buffer.writeInt(0);
	}
}
