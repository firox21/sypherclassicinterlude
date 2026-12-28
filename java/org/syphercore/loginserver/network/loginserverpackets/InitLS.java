package org.syphercore.loginserver.network.loginserverpackets;

import org.syphercore.commons.network.base.BaseWritablePacket;
import org.syphercore.loginserver.LoginServer;

public class InitLS extends BaseWritablePacket
{
	public InitLS(byte[] publickey)
	{
		writeByte(0x00);
		writeInt(LoginServer.PROTOCOL_REV);
		writeInt(publickey.length);
		writeBytes(publickey);
	}
}
