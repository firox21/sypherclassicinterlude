package org.emrgcore.loginserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.loginserver.enums.LoginFailReason;
import org.emrgcore.loginserver.network.LoginClient;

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
