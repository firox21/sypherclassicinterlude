package org.emrgcore.gameserver.model.events.impl;

import org.emrgcore.gameserver.model.events.EventType;

public class OnDayNightChange implements IBaseEvent
{
	private final boolean _isNight;
	
	public OnDayNightChange(boolean isNight)
	{
		_isNight = isNight;
	}
	
	public boolean isNight()
	{
		return _isNight;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_DAY_NIGHT_CHANGE;
	}
}
