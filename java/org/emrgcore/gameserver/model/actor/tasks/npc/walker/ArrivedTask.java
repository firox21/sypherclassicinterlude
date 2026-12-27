package org.emrgcore.gameserver.model.actor.tasks.npc.walker;

import org.emrgcore.gameserver.instancemanager.WalkingManager;
import org.emrgcore.gameserver.model.WalkInfo;
import org.emrgcore.gameserver.model.actor.Npc;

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
