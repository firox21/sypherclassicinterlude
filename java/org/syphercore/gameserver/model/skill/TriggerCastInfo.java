package org.syphercore.gameserver.model.skill;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.instance.Item;

public class TriggerCastInfo
{
	private final Creature _creature;
	private final WorldObject _target;
	private final Skill _skill;
	private final Item _item;
	private final boolean _ignoreTargetType;
	
	public TriggerCastInfo(Creature creature, WorldObject target, Skill skill, Item item, boolean ignoreTargetType)
	{
		_creature = creature;
		_target = target;
		_skill = skill;
		_item = item;
		_ignoreTargetType = ignoreTargetType;
	}
	
	public Creature getCreature()
	{
		return _creature;
	}
	
	public WorldObject getTarget()
	{
		return _target;
	}
	
	public Skill getSkill()
	{
		return _skill;
	}
	
	public Item getItem()
	{
		return _item;
	}
	
	public boolean isIgnoreTargetType()
	{
		return _ignoreTargetType;
	}
}
