package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.Mentee;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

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
