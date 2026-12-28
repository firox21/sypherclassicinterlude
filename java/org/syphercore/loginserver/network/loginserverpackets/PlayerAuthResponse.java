package org.syphercore.loginserver.network.loginserverpackets;

import org.syphercore.commons.network.base.BaseWritablePacket;

public class PlayerAuthResponse extends BaseWritablePacket
{
	public PlayerAuthResponse(String account, boolean response)
	{
		writeByte(0x03);
		writeString(account);
		writeByte(response ? 1 : 0);
	}
}
