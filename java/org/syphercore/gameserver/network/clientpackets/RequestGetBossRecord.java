package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.PacketLogger;

/**
 * Format: (ch) d
 */
public class RequestGetBossRecord extends ClientPacket
{
	private int _bossId;
	
	@Override
	protected void readImpl()
	{
		_bossId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		PacketLogger.warning(player + " (boss ID: " + _bossId + ") used unsuded packet " + RequestGetBossRecord.class.getSimpleName());
	}
}