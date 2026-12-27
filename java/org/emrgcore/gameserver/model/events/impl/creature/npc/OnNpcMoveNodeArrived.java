package org.emrgcore.gameserver.model.events.impl.creature.npc;

import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnNpcMoveNodeArrived implements IBaseEvent
{
	private final Npc _npc;
	
	public OnNpcMoveNodeArrived(Npc npc)
	{
		_npc = npc;
	}
	
	public Npc getNpc()
	{
		return _npc;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_MOVE_NODE_ARRIVED;
	}
}
