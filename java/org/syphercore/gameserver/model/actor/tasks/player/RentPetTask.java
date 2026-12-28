package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated to dismount player from rented pet.
 */
public class RentPetTask implements Runnable
{
	private final Player _player;
	
	public RentPetTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.stopRentPet();
		}
	}
}
