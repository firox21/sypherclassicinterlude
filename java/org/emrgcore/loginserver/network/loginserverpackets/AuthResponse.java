package org.emrgcore.loginserver.network.loginserverpackets;

import org.emrgcore.commons.network.base.BaseWritablePacket;
import org.emrgcore.loginserver.GameServerTable;

public class AuthResponse extends BaseWritablePacket
{
	public AuthResponse(int serverId)
	{
		writeByte(0x02);
		writeByte(serverId);
		writeString(GameServerTable.getInstance().getServerNameById(serverId));
	}
}
