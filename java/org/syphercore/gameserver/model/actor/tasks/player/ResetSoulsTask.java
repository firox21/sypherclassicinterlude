package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated to reset player's current souls.
 */
public class ResetSoulsTask implements Runnable
{
	private final Player _player;
	
	public ResetSoulsTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.clearSouls();
		}
	}
}
