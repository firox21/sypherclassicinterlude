package org.syphercore.gameserver.model.variables;

import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;

/**
 * NPC Variables implementation.
 */
public class NpcVariables extends AbstractVariables
{
	@Override
	public int getInt(String key)
	{
		return super.getInt(key, 0);
	}
	
	@Override
	public boolean restoreMe()
	{
		return true;
	}
	
	@Override
	public boolean storeMe()
	{
		return true;
	}
	
	@Override
	public boolean deleteMe()
	{
		return true;
	}
	
	/**
	 * Gets the stored player.
	 * @param name the name of the variable
	 * @return the stored player or {@code null}
	 */
	public Player getPlayer(String name)
	{
		return getObject(name, Player.class);
	}
	
	/**
	 * Gets the stored summon.
	 * @param name the name of the variable
	 * @return the stored summon or {@code null}
	 */
	public Summon getSummon(String name)
	{
		return getObject(name, Summon.class);
	}
}