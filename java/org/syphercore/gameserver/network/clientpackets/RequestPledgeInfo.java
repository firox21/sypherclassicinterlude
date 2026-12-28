package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.network.serverpackets.PledgeInfo;

public class RequestPledgeInfo extends ClientPacket
{
	private int _clanId;
	
	@Override
	protected void readImpl()
	{
		_clanId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Clan clan = ClanTable.getInstance().getClan(_clanId);
		if (clan == null)
		{
			return; // we have no clan data ?!? should not happen
		}
		
		player.sendPacket(new PledgeInfo(clan));
	}
}
