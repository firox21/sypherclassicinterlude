package org.syphercore.loginserver.network.loginserverpackets;

import org.syphercore.commons.network.base.BaseWritablePacket;
import org.syphercore.loginserver.GameServerTable;

public class AuthResponse extends BaseWritablePacket
{
	public AuthResponse(int serverId)
	{
		writeByte(0x02);
		writeByte(serverId);
		writeString(GameServerTable.getInstance().getServerNameById(serverId));
	}
}
