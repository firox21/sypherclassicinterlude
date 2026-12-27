package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerPressTutorialMark implements IBaseEvent
{
	private final Player _player;
	private final int _markId;
	
	public OnPlayerPressTutorialMark(Player player, int markId)
	{
		_player = player;
		_markId = markId;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getMarkId()
	{
		return _markId;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_PRESS_TUTORIAL_MARK;
	}
}
