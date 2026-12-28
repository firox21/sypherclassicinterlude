package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerMentorStatus implements IBaseEvent
{
	private final Player _mentor;
	private final boolean _isOnline;
	
	public OnPlayerMentorStatus(Player mentor, boolean isOnline)
	{
		_mentor = mentor;
		_isOnline = isOnline;
	}
	
	public Player getMentor()
	{
		return _mentor;
	}
	
	public boolean isMentorOnline()
	{
		return _isOnline;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_MENTOR_STATUS;
	}
}
