package org.syphercore.loginserver.network.serverpackets;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.loginserver.network.LoginClient;

public class PIAgreementAck extends LoginServerPacket
{
	private final int _accountId;
	private final int _status;
	
	public PIAgreementAck(int accountId, int status)
	{
		_accountId = accountId;
		_status = status;
	}
	
	@Override
	protected void writeImpl(LoginClient client, WritableBuffer buffer)
	{
		buffer.writeByte(0x12);
		buffer.writeInt(_accountId);
		buffer.writeByte(_status);
	}
}
