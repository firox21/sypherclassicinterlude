package org.emrgcore.loginserver.network.serverpackets;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.loginserver.network.LoginClient;

public class LoginOtpFail extends LoginServerPacket
{
	@Override
	protected void writeImpl(LoginClient client, WritableBuffer buffer)
	{
		buffer.writeByte(0x0D);
	}
}
