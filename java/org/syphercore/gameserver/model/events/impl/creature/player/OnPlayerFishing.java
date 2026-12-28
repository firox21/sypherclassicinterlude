package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.enums.FishingEndReason;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerFishing implements IBaseEvent
{
	private final Player _player;
	private final FishingEndReason _reason;
	
	public OnPlayerFishing(Player player, FishingEndReason reason)
	{
		_player = player;
		_reason = reason;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public FishingEndReason getReason()
	{
		return _reason;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_FISHING;
	}
}
