package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExListMpccWaiting;

public class RequestExListMpccWaiting extends ClientPacket
{
	private int _page;
	private int _location;
	private int _level;
	
	@Override
	protected void readImpl()
	{
		_page = readInt();
		_location = readInt();
		_level = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new ExListMpccWaiting(_page, _location, _level));
	}
}
