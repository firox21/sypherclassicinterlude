package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated to enable player's inventory.
 */
public class InventoryEnableTask implements Runnable
{
	private final Player _player;
	
	public InventoryEnableTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.setInventoryBlockingStatus(false);
		}
	}
}
