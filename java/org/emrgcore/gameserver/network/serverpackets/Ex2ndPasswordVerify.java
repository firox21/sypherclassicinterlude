package org.emrgcore.gameserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.ServerPackets;

public class Ex2ndPasswordVerify extends ServerPacket
{
	// TODO: Enum
	public static final int PASSWORD_OK = 0;
	public static final int PASSWORD_WRONG = 1;
	public static final int PASSWORD_BAN = 2;
	
	private final int _wrongTentatives;
	private final int _mode;
	
	public Ex2ndPasswordVerify(int mode, int wrongTentatives)
	{
		_mode = mode;
		_wrongTentatives = wrongTentatives;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		ServerPackets.EX_2ND_PASSWORD_VERIFY.writeId(this, buffer);
		buffer.writeInt(_mode);
		buffer.writeInt(_wrongTentatives);
	}
}
