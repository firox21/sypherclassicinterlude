package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerLevelChanged implements IBaseEvent
{
	private final Player _player;
	private final int _oldLevel;
	private final int _newLevel;
	
	public OnPlayerLevelChanged(Player player, int oldLevel, int newLevel)
	{
		_player = player;
		_oldLevel = oldLevel;
		_newLevel = newLevel;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getOldLevel()
	{
		return _oldLevel;
	}
	
	public int getNewLevel()
	{
		return _newLevel;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_LEVEL_CHANGED;
	}
}
