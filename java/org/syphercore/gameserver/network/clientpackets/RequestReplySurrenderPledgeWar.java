package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.PacketLogger;

public class RequestReplySurrenderPledgeWar extends ClientPacket
{
	private String _reqName;
	private int _answer;
	
	@Override
	protected void readImpl()
	{
		_reqName = readString();
		_answer = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		final Player requestor = player.getActiveRequester();
		if (requestor == null)
		{
			return;
		}
		
		if (_answer == 1)
		{
			ClanTable.getInstance().deleteClanWars(requestor.getClanId(), player.getClanId());
		}
		else
		{
			PacketLogger.info(getClass().getSimpleName() + ": Missing implementation for answer: " + _answer + " and name: " + _reqName + "!");
		}
		player.onTransactionRequest(requestor);
	}
}