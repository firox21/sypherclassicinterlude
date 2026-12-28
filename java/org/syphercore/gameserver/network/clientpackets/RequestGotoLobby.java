package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.serverpackets.CharSelectionInfo;

/**
 * (ch)
 */
public class RequestGotoLobby extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final GameClient client = getClient();
		client.sendPacket(new CharSelectionInfo(client.getAccountName(), client.getSessionId().playOkID1));
	}
}
