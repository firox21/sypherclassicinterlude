package org.syphercore.gameserver.handler;

import java.util.logging.Logger;

import org.syphercore.gameserver.model.actor.Player;

/**
 * Community Board interface.
 */
public interface IParseBoardHandler
{
	Logger LOG = Logger.getLogger(IParseBoardHandler.class.getName());
	
	/**
	 * Parses a community board command.
	 * @param command the command
	 * @param player the player
	 * @return
	 */
	boolean parseCommunityBoardCommand(String command, Player player);
	
	/**
	 * Gets the community board commands.
	 * @return the community board commands
	 */
	String[] getCommunityBoardCommands();
}
