package org.emrgcore.gameserver.model.actor.tasks.player;

import org.emrgcore.gameserver.model.actor.Player;

/**
 * Task dedicated to reset player's current charges.
 */
public class ResetChargesTask implements Runnable
{
	private final Player _player;
	
	public ResetChargesTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.clearCharges();
		}
	}
}
