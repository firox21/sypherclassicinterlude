package org.syphercore.gameserver.model.quest;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Abstract event class.
 */
public abstract class Event extends Quest
{
	public Event()
	{
		super(-1);
	}
	
	public abstract boolean eventStart(Player eventMaker);
	
	public abstract boolean eventStop();
	
	public abstract boolean eventBypass(Player player, String bypass);
	
	/**
	 * If the player is registered on this event only, runs cancel registration.
	 * @param player the player attempting to leave registration
	 * @return true if this event removed the player from its queue
	 * @author Dorn
	 */
	public boolean tryLeaveEventRegistration(Player player)
	{
		return false;
	}
}