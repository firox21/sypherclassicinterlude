package org.emrgcore.gameserver.model.events.impl.creature;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnCreatureTeleported implements IBaseEvent
{
	private final Creature _creature;
	
	public OnCreatureTeleported(Creature creature)
	{
		_creature = creature;
	}
	
	public Creature getCreature()
	{
		return _creature;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_TELEPORTED;
	}
}
