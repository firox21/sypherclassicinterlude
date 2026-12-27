package org.emrgcore.loginserver.network.gameserverpackets;

import java.util.logging.Logger;

import org.emrgcore.commons.network.base.BaseReadablePacket;
import org.emrgcore.loginserver.GameServerThread;
import org.emrgcore.loginserver.LoginController;

public class ChangeAccessLevel extends BaseReadablePacket
{
	protected static final Logger LOGGER = Logger.getLogger(ChangeAccessLevel.class.getName());
	
	public ChangeAccessLevel(byte[] decrypt, GameServerThread server)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		final int level = readInt();
		final String account = readString();
		LoginController.getInstance().setAccountAccessLevel(account, level);
		LOGGER.info("Changed " + account + " access level to " + level);
	}
}
