package org.emrgcore.loginserver.network.gameserverpackets;

import org.emrgcore.commons.network.base.BaseReadablePacket;
import org.emrgcore.loginserver.GameServerThread;
import org.emrgcore.loginserver.LoginController;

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
