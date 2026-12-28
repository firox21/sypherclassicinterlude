package org.syphercore.gameserver.network.loginserverpackets.login;

import org.syphercore.commons.network.base.BaseReadablePacket;

public class RequestCharacters extends BaseReadablePacket
{
	private final String _account;
	
	public RequestCharacters(byte[] decrypt)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		_account = readString();
	}
	
	public String getAccount()
	{
		return _account;
	}
}
