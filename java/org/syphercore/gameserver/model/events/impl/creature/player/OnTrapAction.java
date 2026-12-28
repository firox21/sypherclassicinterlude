package org.syphercore.gameserver.model.events.impl.creature.player;

import org.syphercore.gameserver.enums.TrapAction;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.instance.Trap;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

public class OnTrapAction implements IBaseEvent
{
	private final Trap _trap;
	private final Creature _trigger;
	private final TrapAction _action;
	
	public OnTrapAction(Trap trap, Creature trigger, TrapAction action)
	{
		_trap = trap;
		_trigger = trigger;
		_action = action;
	}
	
	public Trap getTrap()
	{
		return _trap;
	}
	
	public Creature getTrigger()
	{
		return _trigger;
	}
	
	public TrapAction getAction()
	{
		return _action;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_TRAP_ACTION;
	}
}
