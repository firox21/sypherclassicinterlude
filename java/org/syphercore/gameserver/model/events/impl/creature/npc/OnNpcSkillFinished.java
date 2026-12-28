package org.syphercore.gameserver.model.events.impl.creature.npc;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.skill.Skill;

public class OnNpcSkillFinished implements IBaseEvent
{
	private final Npc _caster;
	private final Player _target;
	private final Skill _skill;
	
	public OnNpcSkillFinished(Npc caster, Player target, Skill skill)
	{
		_caster = caster;
		_target = target;
		_skill = skill;
	}
	
	public Player getTarget()
	{
		return _target;
	}
	
	public Npc getCaster()
	{
		return _caster;
	}
	
	public Skill getSkill()
	{
		return _skill;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_SKILL_FINISHED;
	}
}
