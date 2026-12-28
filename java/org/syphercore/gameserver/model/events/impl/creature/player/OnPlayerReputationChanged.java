package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerReputationChanged implements IBaseEvent
{
	private final Player _player;
	private final int _oldReputation;
	private final int _newReputation;
	
	public OnPlayerReputationChanged(Player player, int oldReputation, int newReputation)
	{
		_player = player;
		_oldReputation = oldReputation;
		_newReputation = newReputation;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getOldReputation()
	{
		return _oldReputation;
	}
	
	public int getNewReputation()
	{
		return _newReputation;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_REPUTATION_CHANGED;
	}
}
