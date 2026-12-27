package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerSocialAction implements IBaseEvent
{
	private final Player _player;
	private final int _socialActionId;
	
	public OnPlayerSocialAction(Player player, int socialActionId)
	{
		_player = player;
		_socialActionId = socialActionId;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getSocialActionId()
	{
		return _socialActionId;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_SOCIAL_ACTION;
	}
}