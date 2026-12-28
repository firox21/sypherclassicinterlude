package org.syphercore.loginserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.loginserver.enums.AccountKickedReason;
import org.syphercore.loginserver.network.LoginClient;

public class AccountKicked extends LoginServerPacket
{
	private final AccountKickedReason _reason;
	
	public AccountKicked(AccountKickedReason reason)
	{
		_reason = reason;
	}
	
	@Override
	protected void writeImpl(LoginClient client, WritableBuffer buffer)
	{
		buffer.writeByte(0x02);
		buffer.writeInt(_reason.getCode());
	}
}

