package org.syphercore.gameserver.network.loginserverpackets.game;

import org.syphercore.commons.network.base.BaseWritablePacket;

public class ChangePassword extends BaseWritablePacket
{
	public ChangePassword(String accountName, String characterName, String oldPass, String newPass)
	{
		writeByte(0x0B);
		writeString(accountName);
		writeString(characterName);
		writeString(oldPass);
		writeString(newPass);
	}
}