package org.syphercore.gameserver.model.events.impl.creature;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

/**
 * An instantly executed event when Creature attack miss Creature.
 */
public class OnCreatureAttackAvoid implements IBaseEvent
{
	private Creature _attacker;
	private Creature _target;
	private boolean _damageOverTime;
	
	public OnCreatureAttackAvoid()
	{
	}
	
	public Creature getAttacker()
	{
		return _attacker;
	}
	
	public synchronized void setAttacker(Creature attacker)
	{
		_attacker = attacker;
	}
	
	public Creature getTarget()
	{
		return _target;
	}
	
	public synchronized void setTarget(Creature target)
	{
		_target = target;
	}
	
	public boolean isDamageOverTime()
	{
		return _damageOverTime;
	}
	
	public synchronized void setDamageOverTime(boolean damageOverTime)
	{
		_damageOverTime = damageOverTime;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_ATTACK_AVOID;
	}
}