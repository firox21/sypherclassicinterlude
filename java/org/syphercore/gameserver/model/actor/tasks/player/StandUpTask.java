package org.syphercore.gameserver.model.actor.tasks.player;

import org.syphercore.gameserver.ai.CtrlIntention;
import org.syphercore.gameserver.model.actor.Player;

/**
 * Task dedicated to put player to stand up.
 */
public class StandUpTask implements Runnable
{
	private final Player _player;
	
	public StandUpTask(Player player)
	{
		_player = player;
	}
	
	@Override
	public void run()
	{
		if (_player == null)
		{
			return;
		}
		
		_player.setBlockActions(false);
		_player.setSitting(false);
		_player.setSittingProgress(false);
		_player.getAI().setIntention(CtrlIntention.AI_INTENTION_IDLE);
	}
}
