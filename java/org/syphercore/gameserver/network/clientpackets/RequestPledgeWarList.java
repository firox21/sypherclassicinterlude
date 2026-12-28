package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.network.serverpackets.PledgeReceiveWarList;

/**
 * Format: (ch) dd
 */
public class RequestPledgeWarList extends ClientPacket
{
	@SuppressWarnings("unused")
	private int _page;
	private int _tab;
	
	@Override
	protected void readImpl()
	{
		_page = readInt();
		_tab = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return;
		}
		
		player.sendPacket(new PledgeReceiveWarList(clan, _tab));
	}
}