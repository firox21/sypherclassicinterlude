package org.syphercore.gameserver.model.events.impl.creature;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * An instantly executed event when Creature is attacked by Creature.
 */
public class OnCreatureDamageReceived implements IBaseEvent
{
	private Creature _attacker;
	private Creature _target;
	private double _damage;
	private Skill _skill;
	private boolean _crit;
	private boolean _damageOverTime;
	private boolean _reflect;
	
	public OnCreatureDamageReceived()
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
	
	public double getDamage()
	{
		return _damage;
	}
	
	public synchronized void setDamage(double damage)
	{
		_damage = damage;
	}
	
	public Skill getSkill()
	{
		return _skill;
	}
	
	public synchronized void setSkill(Skill skill)
	{
		_skill = skill;
	}
	
	public boolean isCritical()
	{
		return _crit;
	}
	
	public synchronized void setCritical(boolean crit)
	{
		_crit = crit;
	}
	
	public boolean isDamageOverTime()
	{
		return _damageOverTime;
	}
	
	public synchronized void setDamageOverTime(boolean damageOverTime)
	{
		_damageOverTime = damageOverTime;
	}
	
	public boolean isReflect()
	{
		return _reflect;
	}
	
	public synchronized void setReflect(boolean reflect)
	{
		_reflect = reflect;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_DAMAGE_RECEIVED;
	}
}