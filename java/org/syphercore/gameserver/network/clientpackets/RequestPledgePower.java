package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.clan.ClanPrivilege;
import org.syphercore.gameserver.network.serverpackets.ManagePledgePower;

public class RequestPledgePower extends ClientPacket
{
	private int _rank;
	private int _action;
	private int _privs;
	
	@Override
	protected void readImpl()
	{
		_rank = readInt();
		_action = readInt();
		if (_action == 2)
		{
			_privs = readInt();
		}
		else
		{
			_privs = 0;
		}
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
		player.sendPacket(new ManagePledgePower(clan, _action, _rank));
		if ((_action == 2) && player.isClanLeader())
		{
			if (_rank == 9)
			{
				// The rights below cannot be bestowed upon Academy members:
				// Join a clan or be dismissed
				// Title management, crest management, master management, level management,
				// bulletin board administration
				// Clan war, right to dismiss, set functions
				// Auction, manage taxes, attack/defend registration, mercenary management
				// => Leaves only CP_CL_VIEW_WAREHOUSE, CP_CH_OPEN_DOOR, CP_CS_OPEN_DOOR?
				_privs &= ClanPrivilege.CL_VIEW_WAREHOUSE.getBitmask() | ClanPrivilege.CH_OPEN_DOOR.getBitmask() | ClanPrivilege.CS_OPEN_DOOR.getBitmask();
			}
			clan.setRankPrivs(_rank, _privs);
		}
	}
}