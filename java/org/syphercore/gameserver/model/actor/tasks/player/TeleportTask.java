package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Player;

public class TeleportTask implements Runnable
{
	private final Player _player;
	private final Location _loc;
	
	public TeleportTask(Player player, Location loc)
	{
		_player = player;
		_loc = loc;
	}
	
	@Override
	public void run()
	{
		if ((_player != null) && _player.isOnline())
		{
			_player.teleToLocation(_loc, true);
		}
	}
}
