package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerBypass implements IBaseEvent
{
	private final Player _player;
	private final String _command;
	
	public OnPlayerBypass(Player player, String command)
	{
		_player = player;
		_command = command;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public String getCommand()
	{
		return _command;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_BYPASS;
	}
}
