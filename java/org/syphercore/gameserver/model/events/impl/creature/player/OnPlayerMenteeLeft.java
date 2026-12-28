package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.Mentee;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerMenteeLeft implements IBaseEvent
{
	private final Mentee _mentor;
	private final Player _mentee;
	
	public OnPlayerMenteeLeft(Mentee mentor, Player mentee)
	{
		_mentor = mentor;
		_mentee = mentee;
	}
	
	public Mentee getMentor()
	{
		return _mentor;
	}
	
	public Player getMentee()
	{
		return _mentee;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_MENTEE_LEFT;
	}
}
