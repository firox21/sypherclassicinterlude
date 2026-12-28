package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated to put player to sit down.
 */
public class SitDownTask implements Runnable
{
	private final Player _player;
	
	public SitDownTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.setBlockActions(true);
			_player.setSittingProgress(false);
		}
	}
}
