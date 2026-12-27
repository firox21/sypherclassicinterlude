package org.emrgcore.gameserver.model.events.impl.creature.npc;

import org.emrgcore.gameserver.model.actor.Npc;
import org.emrgcore.gameserver.model.actor.Player;
import org.emrgcore.gameserver.model.events.EventType;
import org.emrgcore.gameserver.model.events.impl.IBaseEvent;

public class OnNpcMenuSelect implements IBaseEvent
{
	private final Player _player;
	private final Npc _npc;
	private final int _ask;
	private final int _reply;
	
	/**
	 * @param player
	 * @param npc
	 * @param ask
	 * @param reply
	 */
	public OnNpcMenuSelect(Player player, Npc npc, int ask, int reply)
	{
		_player = player;
		_npc = npc;
		_ask = ask;
		_reply = reply;
	}
	
	public Player getTalker()
	{
		return _player;
	}
	
	public Npc getNpc()
	{
		return _npc;
	}
	
	public int getAsk()
	{
		return _ask;
	}
	
	public int getReply()
	{
		return _reply;
	}
	
	@Override
	public EventType getType()
	{
		return EventType.ON_NPC_MENU_SELECT;
	}
}
