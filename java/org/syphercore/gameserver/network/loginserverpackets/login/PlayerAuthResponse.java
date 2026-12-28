package org.syphercore.gameserver.network.loginserverpackets.login;

import org.syphercore.commons.network.base.BaseReadablePacket;

public class PlayerAuthResponse extends BaseReadablePacket
{
	private final String _account;
	private final boolean _authed;
	
	public PlayerAuthResponse(byte[] decrypt)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		_account = readString();
		_authed = readByte() != 0;
	}
	
	public String getAccount()
	{
		return _account;
	}
	
	public boolean isAuthed()
	{
		return _authed;
	}
}