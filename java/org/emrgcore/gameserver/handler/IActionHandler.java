package org.emrgcore.gameserver.handler;

import java.util.logging.Logger;

import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Player;

public interface IActionHandler
{
	Logger LOGGER = Logger.getLogger(IActionHandler.class.getName());
	
	boolean action(Player player, WorldObject target, boolean interact);
	
	InstanceType getInstanceType();
}