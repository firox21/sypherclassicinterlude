package org.emrgcore.gameserver.network.serverpackets.pledgebonus;

import org.emrgcore.commons.network.WritableBuffer;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.GameClient;
import org.emrgcore.gameserver.network.PacketLogger;
import org.emrgcore.gameserver.network.serverpackets.ServerPacket;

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
