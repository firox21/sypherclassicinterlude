package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerMenteeStatus implements IBaseEvent
{
	private final Player _mentee;
	private final boolean _isOnline;
	
	public OnPlayerMenteeStatus(Player mentee, boolean isOnline)
	{
		_mentee = mentee;
		_isOnline = isOnline;
	}
	
	public Player getMentee()
	{
		return _mentee;
	}
	
	public boolean isMenteeOnline()
	{
		return _isOnline;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_MENTEE_STATUS;
	}
}
