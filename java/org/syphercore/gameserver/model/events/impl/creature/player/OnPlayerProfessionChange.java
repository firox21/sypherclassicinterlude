package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.PlayerTemplate;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerProfessionChange implements IBaseEvent
{
	private final Player _player;
	private final PlayerTemplate _template;
	private final boolean _isSubClass;
	
	public OnPlayerProfessionChange(Player player, PlayerTemplate template, boolean isSubClass)
	{
		_player = player;
		_template = template;
		_isSubClass = isSubClass;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public PlayerTemplate getTemplate()
	{
		return _template;
	}
	
	public boolean isSubClass()
	{
		return _isSubClass;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_PROFESSION_CHANGE;
	}
}
