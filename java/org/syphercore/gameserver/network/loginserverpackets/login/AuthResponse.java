package org.syphercore.gameserver.network.loginserverpackets.login;

import org.syphercore.commons.network.base.BaseReadablePacket;

public class AuthResponse extends BaseReadablePacket
{
	private final int _serverId;
	private final String _serverName;
	
	public AuthResponse(byte[] decrypt)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		_serverId = readByte();
		_serverName = readString();
	}
	
	public int getServerId()
	{
		return _serverId;
	}
	
	public String getServerName()
	{
		return _serverName;
	}
}
