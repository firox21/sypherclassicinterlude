package org.syphercore.gameserver.model.actor.tasks.npc.walker;

import org.syphercore.gameserver.instancemanager.WalkingManager;
import org.syphercore.gameserver.model.WalkInfo;
import org.syphercore.gameserver.model.actor.Npc;

/**
 * Walker arrive task.
 */
public class ArrivedTask implements Runnable
{
	private final WalkInfo _walk;
	private final Npc _npc;
	
	public ArrivedTask(Npc npc, WalkInfo walk)
	{
		_npc = npc;
		_walk = walk;
	}
	
	@Override
	public void run()
	{
		_npc.broadcastInfo();
		_walk.setBlocked(false);
		WalkingManager.getInstance().startMoving(_npc, _walk.getRoute().getName());
	}
}
