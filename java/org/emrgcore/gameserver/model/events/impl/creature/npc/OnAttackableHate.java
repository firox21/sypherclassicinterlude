package org.emrgcore.gameserver.model.events.impl.creature.npc;

import org.emrgcore.gameserver.model.actor.Attackable;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnAttackableHate implements IBaseEvent
{
	private final Attackable _npc;
	private final Player _player;
	private final boolean _isSummon;
	
	public OnAttackableHate(Attackable npc, Player player, boolean isSummon)
	{
		_npc = npc;
		_player = player;
		_isSummon = isSummon;
	}
	
	public Attackable getNpc()
	{
		return _npc;
	}
	
	public Player getPlayer()
	{
		return _player;
	}
	
	public boolean isSummon()
	{
		return _isSummon;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_HATE;
	}
}