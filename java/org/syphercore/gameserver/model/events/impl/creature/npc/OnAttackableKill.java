package org.syphercore.gameserver.model.events.impl.creature.npc;

import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.IBaseEvent;

/**
 * An instantly executed event when Attackable is killed by Player.
 */
public class OnAttackableKill implements IBaseEvent
{
	private final Player _attacker;
	private final Attackable _target;
	private final boolean _isSummon;
	
	public OnAttackableKill(Player attacker, Attackable target, boolean isSummon)
	{
		_attacker = attacker;
		_target = target;
		_isSummon = isSummon;
	}
	
	public Player getAttacker()
	{
		return _attacker;
	}
	
	public Attackable getTarget()
	{
		return _target;
	}
	
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_ATTACKABLE_KILL;
	}
}