package org.syphercore.gameserver.model.events.impl.creature;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * An instantly executed event when Creature is attacked by Creature.
 */
public class OnCreatureAttacked implements IBaseEvent
{
	private Creature _attacker;
	private Creature _target;
	private Skill _skill;
	
	public OnCreatureAttacked()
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
	
	public Skill getSkill()
	{
		return _skill;
	}
	
	public synchronized void setSkill(Skill skill)
	{
		_skill = skill;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_ATTACKED;
	}
}