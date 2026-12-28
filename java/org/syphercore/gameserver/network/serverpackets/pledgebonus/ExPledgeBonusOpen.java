package org.syphercore.gameserver.network.serverpackets.pledgebonus;

import org.syphercore.commons.network.WritableBuffer;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.network.GameClient;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.serverpackets.ServerPacket;

public class ExPledgeBonusOpen extends ServerPacket
{
	private final Player _player;
	
	public ExPledgeBonusOpen(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WritableBuffer buffer)
	{
		final Clan clan = _player.getClan();
		if (clan == null)
		{
			PacketLogger.warning("Player: " + _player + " attempting to write to a null clan!");
			return;
		}
		
		// General OP Code
		
	}
}
