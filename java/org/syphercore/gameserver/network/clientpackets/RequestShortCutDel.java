package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.actor.Player;

public class RequestShortCutDel extends ClientPacket
{
	private int _slot;
	private int _page;
	
	@Override
	protected void readImpl()
	{
		final int id = readInt();
		_slot = id % 12;
		_page = id / 12;
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if ((_page > 19) || (_page < 0))
		{
			return;
		}
		
		player.deleteShortCut(_slot, _page);
		// client needs no confirmation. this packet is just to inform the server
	}
}
