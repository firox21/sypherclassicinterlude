package org.syphercore.gameserver.handler;

import java.util.logging.Logger;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;

public interface IActionShiftHandler
{
	Logger LOGGER = Logger.getLogger(IActionShiftHandler.class.getName());
	
	boolean action(Player player, WorldObject target, boolean interact);
	
	InstanceType getInstanceType();
}