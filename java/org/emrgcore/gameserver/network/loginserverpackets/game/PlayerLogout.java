package org.emrgcore.gameserver.network.loginserverpackets.game;

import org.emrgcore.commons.network.base.BaseWritablePacket;

public class PlayerLogout extends BaseWritablePacket
{
	public PlayerLogout(String player)
	{
		writeByte(0x03);
		writeString(player);
	}
}