package org.syphercore.loginserver.network.loginserverpackets;

import org.syphercore.commons.network.base.BaseWritablePacket;

public class KickPlayer extends BaseWritablePacket
{
	public KickPlayer(String account)
	{
		writeByte(0x04);
		writeString(account);
	}
}
