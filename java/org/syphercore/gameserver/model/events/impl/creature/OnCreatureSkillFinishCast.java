package org.syphercore.gameserver.model.events.impl.creature;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * An instantly executed event when Caster has finished using a skill.
 */
public class OnCreatureSkillFinishCast implements IBaseEvent
{
	private Creature _caster;
	private WorldObject _target;
	private Skill _skill;
	private boolean _simultaneously;
	
	public OnCreatureSkillFinishCast()
	{
	}
	
	public Creature getCaster()
	{
		return _caster;
	}
	
	public synchronized void setCaster(Creature caster)
	{
		_caster = caster;
	}
	
	public WorldObject getTarget()
	{
		return _target;
	}
	
	public synchronized void setTarget(WorldObject target)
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
	
	public boolean isSimultaneously()
	{
		return _simultaneously;
	}
	
	public synchronized void setSimultaneously(boolean simultaneously)
	{
		_simultaneously = simultaneously;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_SKILL_FINISH_CAST;
	}
}