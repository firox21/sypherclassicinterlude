package org.emrgcore.gameserver.handler;

import org.emrgcore.gameserver.enums.ChatType;
import org.emrgcore.gameserver.model.actor.Player;

/**
 * Interface for chat handlers
 */
public interface IChatHandler
{
	/**
	 * Handles a specific type of chat messages
	 * @param type
	 * @param player
	 * @param target
	 * @param text
	 */
	void handleChat(ChatType type, Player player, String target, String text);
	
	/**
	 * Returns a list of all chat types registered to this handler
	 * @return
	 */
	ChatType[] getChatTypeList();
}