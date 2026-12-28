package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.enums.ChatType;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerChat implements IBaseEvent
{
	private final Player _player;
	private final String _target;
	private final String _text;
	private final ChatType _type;
	
	public OnPlayerChat(Player player, String target, String text, ChatType type)
	{
		_player = player;
		_target = target;
		_text = text;
		_type = type;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public String getTarget()
	{
		return _target;
	}
	
	public String getText()
	{
		return _text;
	}
	
	public ChatType getChatType()
	{
		return _type;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_CHAT;
	}
}
