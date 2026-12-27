package org.emrgcore.gameserver.network.loginserverpackets.game;

import org.emrgcore.commons.network.base.BaseWritablePacket;

public class ChangeAccessLevel extends BaseWritablePacket
{
	public ChangeAccessLevel(String player, int access)
	{
		writeByte(0x04);
		writeInt(access);
		writeString(player);
	}
}