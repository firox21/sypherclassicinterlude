package org.syphercore.gameserver.network.clientpackets.mentoring;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.network.clientpackets.ClientPacket;
import org.syphercore.gameserver.network.serverpackets.mentoring.ListMenteeWaiting;

public class RequestMenteeWaitingList extends ClientPacket
{
	private int _page;
	private int _minLevel;
	private int _maxLevel;
	
	@Override
	protected void readImpl()
	{
		_page = readInt();
		_minLevel = readInt();
		_maxLevel = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new ListMenteeWaiting(_page, _minLevel, _maxLevel));
	}
}
