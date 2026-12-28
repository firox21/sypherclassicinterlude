package org.syphercore.gameserver.model.events.impl.sieges;

import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;
import org.syphercore.gameserver.model.siege.Siege;

public class OnCastleSiegeOwnerChange implements IBaseEvent
{
	private final Siege _siege;
	
	public OnCastleSiegeOwnerChange(Siege siege)
	{
		_siege = siege;
	}
	
	public Siege getSiege()
	{
		return _siege;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_CASTLE_SIEGE_OWNER_CHANGE;
	}
}
