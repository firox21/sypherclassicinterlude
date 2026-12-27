package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Summon;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerSummonTalk implements IBaseEvent
{
	private final Summon _summon;
	
	public OnPlayerSummonTalk(Summon summon)
	{
		_summon = summon;
	}
	
	public Summon getSummon()
	{
		return _summon;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_SUMMON_TALK;
	}
}
