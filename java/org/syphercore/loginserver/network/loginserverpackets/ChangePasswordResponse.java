package org.syphercore.loginserver.network.loginserverpackets;

import org.syphercore.commons.network.base.BaseWritablePacket;

public class ChangePasswordResponse extends BaseWritablePacket
{
	public ChangePasswordResponse(String characterName, String msgToSend)
	{
		writeByte(0x06);
		writeString(characterName);
		writeString(msgToSend);
	}
}