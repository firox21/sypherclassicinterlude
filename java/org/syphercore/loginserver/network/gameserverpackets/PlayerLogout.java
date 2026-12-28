package org.syphercore.loginserver.network.gameserverpackets;

import java.util.logging.Logger;

import org.syphercore.commons.network.base.BaseReadablePacket;
import org.syphercore.loginserver.GameServerThread;

public class PlayerLogout extends BaseReadablePacket
{
	protected static final Logger LOGGER = Logger.getLogger(PlayerLogout.class.getName());
	
	public PlayerLogout(byte[] decrypt, GameServerThread server)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		final String account = readString();
		server.removeAccountOnGameServer(account);
	}
}
