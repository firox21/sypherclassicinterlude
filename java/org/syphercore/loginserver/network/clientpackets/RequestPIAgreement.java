package org.syphercore.loginserver.network.clientpackets;

import org.syphercore.loginserver.network.serverpackets.PIAgreementAck;

public class RequestPIAgreement extends LoginClientPacket
{
	private int _accountId;
	private int _status;
	
	@Override
	protected boolean readImpl()
	{
		_accountId = readInt();
		_status = readByte();
		return true;
	}
	
	@Override
	public void run()
	{
		getClient().sendPacket(new PIAgreementAck(_accountId, _status));
	}
}
