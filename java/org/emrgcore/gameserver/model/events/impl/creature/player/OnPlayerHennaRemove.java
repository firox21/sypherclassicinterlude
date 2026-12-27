package org.emrgcore.gameserver.model.events.impl.creature.player;

import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;
import org.emrgcore.gameserver.model.item.Henna;

public class OnPlayerHennaRemove implements IBaseEvent
{
	private final Player _player;
	private final Henna _henna;
	
	public OnPlayerHennaRemove(Player player, Henna henna)
	{
		_player = player;
		_henna = henna;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public Henna getHenna()
	{
		return _henna;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_HENNA_REMOVE;
	}
}
