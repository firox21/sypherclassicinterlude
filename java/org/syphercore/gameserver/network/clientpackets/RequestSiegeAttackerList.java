package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.siege.Castle;
import org.syphercore.gameserver.network.serverpackets.SiegeAttackerList;

public class RequestSiegeAttackerList extends ClientPacket
{
	private int _castleId;
	
	@Override
	protected void readImpl()
	{
		_castleId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Castle castle = CastleManager.getInstance().getCastleById(_castleId);
		if (castle == null)
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new SiegeAttackerList(castle));
	}
}
