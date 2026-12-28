package org.syphercore.gameserver.instancemanager.tasks;

import org.syphercore.gameserver.instancemanager.WalkingManager;
import org.syphercore.gameserver.model.actor.Npc;

/**
 * Task which starts npc movement.
 */
public class StartMovingTask implements Runnable
{
	final Npc _npc;
	final String _routeName;
	
	public StartMovingTask(Npc npc, String routeName)
	{
		_npc = npc;
		_routeName = routeName;
	}
	
	@Override
	public void run()
	{
		if (_npc != null)
		{
			WalkingManager.getInstance().startMoving(_npc, _routeName);
		}
	}
}
