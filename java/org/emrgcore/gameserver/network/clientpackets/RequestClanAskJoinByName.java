package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.clan.Clan;
import org.emrgcore.gameserver.network.serverpackets.AskJoinPledge;

public class RequestClanAskJoinByName extends ClientPacket
{
	private String _playerName;
	private int _pledgeType;
	
	@Override
	protected void readImpl()
	{
		_playerName = readString();
		_pledgeType = readInt();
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
		
		final Player invitedPlayer = World.getInstance().getPlayer(_playerName);
		if (!clan.checkClanJoinCondition(player, invitedPlayer, _pledgeType))
		{
			return;
		}
		if (!player.getRequest().setRequest(invitedPlayer, this))
		{
			return;
		}
		
		invitedPlayer.sendPacket(new AskJoinPledge(player, _pledgeType, clan.getName()));
	}
	
	public int getPledgeType()
	{
		return _pledgeType;
	}
}