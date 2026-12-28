package org.syphercore.gameserver.handler;

import org.syphercore.gameserver.model.ActionDataHolder;
import org.syphercore.gameserver.model.actor.Player;

public interface IPlayerActionHandler
{
	void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed);
}