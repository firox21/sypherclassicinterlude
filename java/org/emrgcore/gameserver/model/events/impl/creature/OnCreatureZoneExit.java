package org.emrgcore.gameserver.model.events.impl.creature;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.zone.ZoneType;

public class OnCreatureZoneExit implements IBaseEvent
{
	private final Creature _creature;
	private final ZoneType _zone;
	
	public OnCreatureZoneExit(Creature creature, ZoneType zone)
	{
		_creature = creature;
		_zone = zone;
	}
	
	public Creature getCreature()
	{
		return _creature;
	}
	
	public ZoneType getZone()
	{
		return _zone;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CREATURE_ZONE_EXIT;
	}
}
