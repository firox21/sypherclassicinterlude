package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerFameChanged implements IBaseEvent
{
	private final Player _player;
	private final int _oldFame;
	private final int _newFame;
	
	public OnPlayerFameChanged(Player player, int oldFame, int newFame)
	{
		_player = player;
		_oldFame = oldFame;
		_newFame = newFame;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getOldFame()
	{
		return _oldFame;
	}
	
	public int getNewFame()
	{
		return _newFame;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_FAME_CHANGED;
	}
}
