package org.emrgcore.loginserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.loginserver.enums.PlayFailReason;
import org.emrgcore.loginserver.network.LoginClient;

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
