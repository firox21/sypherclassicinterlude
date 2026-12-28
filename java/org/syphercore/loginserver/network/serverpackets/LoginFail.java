package org.syphercore.loginserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.loginserver.enums.LoginFailReason;
import org.syphercore.loginserver.network.LoginClient;

/**
 * Format: d d: the failure reason
 */
public class LoginFail extends LoginServerPacket
{
	private final LoginFailReason _reason;
	
	public LoginFail(LoginFailReason reason)
	{
		_reason = reason;
	}
	
	@Override
	protected void writeImpl(LoginClient client, WritableBuffer buffer)
	{
		buffer.writeByte(0x01);
		buffer.writeByte(_reason.getCode());
	}
}
