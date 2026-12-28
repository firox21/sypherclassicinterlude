package org.syphercore.gameserver.model.actor.tasks.npc.trap;

import org.syphercore.gameserver.model.actor.instance.Trap;

/**
 * Trap unsummon task.
 */
public class TrapUnsummonTask implements Runnable
{
	private final Trap _trap;
	
	public TrapUnsummonTask(Trap trap)
	{
		_trap = trap;
	}
	
	@Override
	public void run()
	{
		_trap.unSummon();
	}
}