package org.syphercore.loginserver.network.gameserverpackets;

import org.syphercore.commons.network.base.BaseReadablePacket;
import org.syphercore.loginserver.GameServerThread;

public class PlayerInGame extends BaseReadablePacket
{
	public PlayerInGame(byte[] decrypt, GameServerThread server)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		final int size = readShort();
		for (int i = 0; i < size; i++)
		{
			final String account = readString();
			server.addAccountOnGameServer(account);
		}
	}
}
