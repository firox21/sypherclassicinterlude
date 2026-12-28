package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.Config;
import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class ShortBuffStatusUpdate extends ServerPacket
{
	public static final ShortBuffStatusUpdate RESET_SHORT_BUFF = new ShortBuffStatusUpdate(0, 0, 0, 0);
	
	private final int _skillId;
	private final int _skillLevel;
	private final int _skillSubLevel;
	private final int _duration;
	
	public ShortBuffStatusUpdate(int skillId, int skillLevel, int skillSubLevel, int duration)
	{
		_skillId = skillId;
		_skillLevel = skillLevel;
		_skillSubLevel = skillSubLevel;
		_duration = duration;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.SHORT_BUFF_STATUS_UPDATE.writeId(this, buffer);
		buffer.writeInt(_skillId);
		buffer.writeShort(_skillLevel);
		if (Config.ABNORMAL_SEND_SUB_LEVEL)
		{
			buffer.writeShort(_skillSubLevel);
		}
		buffer.writeInt(_duration);
	}
}
