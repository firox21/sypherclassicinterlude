package org.emrgcore.gameserver.handler;

import org.emrgcore.gameserver.model.ActionDataHolder;
import org.emrgcore.gameserver.model.actor.Player;

public interface IPlayerActionHandler
{
	void useAction(Player player, ActionDataHolder data, boolean ctrlPressed, boolean shiftPressed);
}