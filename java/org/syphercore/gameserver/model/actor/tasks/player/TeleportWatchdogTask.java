package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated watch for player teleportation.
 */
public class TeleportWatchdogTask implements Runnable
{
	private final Player _player;
	
	public TeleportWatchdogTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if ((_player == null) || !_player.isTeleporting())
		{
			return;
		}
		_player.onTeleported();
	}
}
