package org.syphercore.loginserver.network.loginserverpackets;

import org.syphercore.commons.network.base.BaseWritablePacket;

public class RequestCharacters extends BaseWritablePacket
{
	public RequestCharacters(String account)
	{
		writeByte(0x05);
		writeString(account);
	}
}
