package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

public class HennaDurationTask implements Runnable
{
	private final Player _player;
	private final int _slot;
	
	public HennaDurationTask(Player player, int slot)
	{
		_player = player;
		_slot = slot;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.removeHenna(_slot);
		}
	}
}
