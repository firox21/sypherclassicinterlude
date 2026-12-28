package org.syphercore.gameserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.ServerPackets;

public class Ex2ndPasswordCheck extends ServerPacket
{
	// TODO: Enum
	public static final int PASSWORD_NEW = 0;
	public static final int PASSWORD_PROMPT = 1;
	public static final int PASSWORD_OK = 2;
	
	private final int _windowType;
	
	public Ex2ndPasswordCheck(int windowType)
	{
		_windowType = windowType;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_2ND_PASSWORD_CHECK.writeId(this, buffer);
		buffer.writeInt(_windowType);
		buffer.writeInt(0);
	}
}
