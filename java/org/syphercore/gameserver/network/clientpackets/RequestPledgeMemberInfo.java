package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.clan.ClanMember;
import org.syphercore.gameserver.network.serverpackets.PledgeReceiveMemberInfo;

/**
 * Format: (ch) dS
 */
public class RequestPledgeMemberInfo extends ClientPacket
{
	@SuppressWarnings("unused")
	private int _unk1;
	private String _player;
	
	@Override
	protected void readImpl()
	{
		_unk1 = readInt();
		_player = readString();
	}
	
	@Override
	protected void runImpl()
	{
		// PacketLogger.info("C5: RequestPledgeMemberInfo d:"+_unk1);
		// PacketLogger.info("C5: RequestPledgeMemberInfo S:"+_player);
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		// do we need powers to do that??
		final Clan clan = player.getClan();
		if (clan == null)
		{
			return;
		}
		
		final ClanMember member = clan.getClanMember(_player);
		if (member == null)
		{
			return;
		}
		
		player.sendPacket(new PledgeReceiveMemberInfo(member));
	}
}
