package org.emrgcore.gameserver.model.actor.tasks.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.network.serverpackets.ExVoteSystemInfo;

/**
 * Task dedicated to end player's recommendation bonus.
 */
public class RecoBonusTaskEnd implements Runnable
{
	private final Player _player;
	
	public RecoBonusTaskEnd(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player != null)
		{
			_player.sendPacket(new ExVoteSystemInfo(_player));
		}
	}
}
