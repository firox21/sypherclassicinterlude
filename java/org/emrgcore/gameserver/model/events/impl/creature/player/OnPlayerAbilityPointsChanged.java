package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerAbilityPointsChanged implements IBaseEvent
{
	private final Player _player;
	private final int _newAbilityPoints;
	private final int _oldAbilityPoints;
	
	public OnPlayerAbilityPointsChanged(Player player, int newAbilityPoints, int oldAbilityPoints)
	{
		_player = player;
		_newAbilityPoints = newAbilityPoints;
		_oldAbilityPoints = oldAbilityPoints;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public long getNewAbilityPoints()
	{
		return _newAbilityPoints;
	}
	
	public long getOldAbilityPoints()
	{
		return _oldAbilityPoints;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_ABILITY_POINTS_CHANGED;
	}
}
