package org.syphercore.gameserver.model.events.impl.creature.npc;

import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnNpcCanBeSeen implements IBaseEvent
{
	private final Npc _npc;
	private final Player _player;
	
	public OnNpcCanBeSeen(Npc npc, Player player)
	{
		_npc = npc;
		_player = player;
	}
	
	public Npc getNpc()
	{
		return _npc;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_CAN_BE_SEEN;
	}
}
