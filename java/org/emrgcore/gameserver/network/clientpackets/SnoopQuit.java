package org.emrgcore.gameserver.network.clientpackets;

import org.emrgcore.gameserver.model.World;
import org.emrgcore.gameserver.model.actor.Player;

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
