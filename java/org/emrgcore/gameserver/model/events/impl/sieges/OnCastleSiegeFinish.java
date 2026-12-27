package org.emrgcore.gameserver.model.events.impl.sieges;

import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.siege.Siege;

public class OnCastleSiegeFinish implements IBaseEvent
{
	private final Siege _siege;
	
	public OnCastleSiegeFinish(Siege siege)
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
		return EventType.ON_CASTLE_SIEGE_FINISH;
	}
}
