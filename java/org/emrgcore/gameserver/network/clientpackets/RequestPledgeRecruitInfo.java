package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.data.sql.ClanTable;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.serverpackets.ExPledgeRecruitInfo;

public class RequestPledgeRecruitInfo extends ClientPacket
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
			return;
		}
		
		player.sendPacket(new ExPledgeRecruitInfo(_clanId));
	}
}
