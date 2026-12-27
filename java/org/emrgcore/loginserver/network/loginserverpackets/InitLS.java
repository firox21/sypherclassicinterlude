package org.emrgcore.loginserver.network.loginserverpackets;

import org.emrgcore.commons.network.base.BaseWritablePacket;
import org.emrgcore.loginserver.LoginServer;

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
