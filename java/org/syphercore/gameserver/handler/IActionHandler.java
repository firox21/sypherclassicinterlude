package org.syphercore.gameserver.handler;

import java.util.logging.Logger;

import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;

public interface IActionHandler
{
	Logger LOGGER = Logger.getLogger(IActionHandler.class.getName());
	
	boolean action(Player player, WorldObject target, boolean interact);
	
	InstanceType getInstanceType();
}