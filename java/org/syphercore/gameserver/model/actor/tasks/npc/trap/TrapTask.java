package org.syphercore.gameserver.model.actor.tasks.npc.trap;

import java.util.logging.Logger;

import org.syphercore.gameserver.model.actor.instance.Trap;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.serverpackets.SocialAction;

/**
 * Trap task.
 */
public class TrapTask implements Runnable
{
	private static final Logger LOGGER = Logger.getLogger(TrapTask.class.getName());
	private static final int TICK = 1000; // 1s
	private final Trap _trap;
	
	public TrapTask(Trap trap)
	{
		_trap = trap;
	}
	
	@Override
	public void run()
	{
		try
		{
			if (!_trap.isTriggered())
			{
				if (_trap.hasLifeTime())
				{
					_trap.setRemainingTime(_trap.getRemainingTime() - TICK);
					if (_trap.getRemainingTime() < (_trap.getLifeTime() - 15000))
					{
						_trap.broadcastPacket(new SocialAction(_trap.getObjectId(), 2));
					}
					if (_trap.getRemainingTime() <= 0)
					{
						_trap.triggerTrap(_trap);
						return;
					}
				}
				
				final Skill skill = _trap.getSkill();
				if ((skill != null) && !skill.getTargetsAffected(_trap, _trap).isEmpty())
				{
					_trap.triggerTrap(_trap);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.severe(TrapTask.class.getSimpleName() + ": " + e.getMessage());
			_trap.unSummon();
		}
	}
}
