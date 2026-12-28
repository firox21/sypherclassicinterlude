package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnPlayerProfessionCancel implements IBaseEvent
{
	private final Player _player;
	private final int _classId;
	
	public OnPlayerProfessionCancel(Player player, int classId)
	{
		_player = player;
		_classId = classId;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public int getClassId()
	{
		return _classId;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_PROFESSION_CANCEL;
	}
}