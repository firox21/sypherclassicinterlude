package org.syphercore.loginserver.network.clientpackets;

import org.syphercore.loginserver.enums.LoginFailReason;
import org.syphercore.loginserver.network.ConnectionState;
import org.syphercore.loginserver.network.serverpackets.GGAuth;

/**
 * Format: ddddd
 */
public class AuthGameGuard extends LoginClientPacket
{
	private int _sessionId;
	
	@Override
	protected boolean readImpl()
	{
		if (remaining() >= 20)
		{
			_sessionId = readInt();
			readInt(); // data1
			readInt(); // data2
			readInt(); // data3
			readInt(); // data4
			return true;
		}
		return false;
	}
	
	@Override
	public void run()
	{
		if (_sessionId == getClient().getSessionId())
		{
			getClient().setConnectionState(ConnectionState.AUTHED_GG);
			getClient().sendPacket(new GGAuth(getClient().getSessionId()));
		}
		else
		{
			getClient().close(LoginFailReason.REASON_ACCESS_FAILED);
		}
	}
}
