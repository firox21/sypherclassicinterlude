package org.syphercore.gameserver.network.clientpackets;

import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Player;

public class SnoopQuit extends ClientPacket
{
	private int _snoopID;
	
	@Override
	protected void readImpl()
	{
		_snoopID = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player target = World.getInstance().getPlayer(_snoopID);
		if (target == null)
		{
			return;
		}
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		target.removeSnooper(player);
		player.removeSnooped(target);
	}
}
