package org.syphercore.loginserver.network.gameserverpackets;

import org.syphercore.commons.network.base.BaseReadablePacket;
import org.syphercore.loginserver.GameServerThread;
import org.syphercore.loginserver.LoginController;

/**
 * Thanks to mochitto.
 */
public class ReplyCharacters extends BaseReadablePacket
{
	public ReplyCharacters(byte[] decrypt, GameServerThread server)
	{
		super(decrypt);
		readByte(); // Packet id, it is already processed.
		
		final String account = readString();
		final int chars = readByte();
		final int charsToDel = readByte();
		final long[] charsList = new long[charsToDel];
		for (int i = 0; i < charsToDel; i++)
		{
			charsList[i] = readLong();
		}
		LoginController.getInstance().setCharactersOnServer(account, chars, charsList, server.getServerId());
	}
}
