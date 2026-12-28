package org.syphercore.loginserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.loginserver.enums.PlayFailReason;
import org.syphercore.loginserver.network.LoginClient;

public class PlayFail extends LoginServerPacket
{
	private final PlayFailReason _reason;
	
	public PlayFail(PlayFailReason reason)
	{
		_reason = reason;
	}
	
	@Override
	protected void writeImpl(LoginClient client, WritableBuffer buffer)
	{
		buffer.writeByte(0x06);
		buffer.writeByte(_reason.getCode());
	}
}
