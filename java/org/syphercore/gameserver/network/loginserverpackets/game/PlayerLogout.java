package org.syphercore.gameserver.network.loginserverpackets.game;

import org.syphercore.commons.network.base.BaseWritablePacket;

public class PlayerLogout extends BaseWritablePacket
{
	public PlayerLogout(String player)
	{
		writeByte(0x03);
		writeString(player);
	}
}