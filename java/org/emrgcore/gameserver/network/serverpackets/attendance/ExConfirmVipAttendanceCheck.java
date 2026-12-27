package org.emrgcore.gameserver.network.serverpackets.attendance;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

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
