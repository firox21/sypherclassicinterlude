package org.emrgcore.loginserver.network.loginserverpackets;

import org.emrgcore.commons.network.base.BaseWritablePacket;

public class KickPlayer extends BaseWritablePacket
{
	public KickPlayer(String account)
	{
		writeByte(0x04);
		writeString(account);
	}
}
