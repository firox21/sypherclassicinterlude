package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated to dismount player from pet.
 */
public class DismountTask implements Runnable
{
	private final Player _player;
	
	public DismountTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.dismount();
		}
	}
}
