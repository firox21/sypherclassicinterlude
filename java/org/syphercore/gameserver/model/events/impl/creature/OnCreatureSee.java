package org.syphercore.gameserver.model.events.impl.creature;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnCreatureSee implements IBaseEvent
{
	private final Creature _creature;
	private final Creature _seen;
	
	public OnCreatureSee(Creature creature, Creature seen)
	{
		_creature = creature;
		_seen = seen;
	}
	
	public Creature getCreature()
	{
		return _creature;
	}
	
	public Creature getSeen()
	{
		return _seen;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_SEE;
	}
}