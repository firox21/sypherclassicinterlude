package org.emrgcore.gameserver.handler;

import java.util.logging.Logger;

import org.emrgcore.gameserver.enums.InstanceType;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Player;

public interface IActionShiftHandler
{
	Logger LOGGER = Logger.getLogger(IActionShiftHandler.class.getName());
	
	boolean action(Player player, WorldObject target, boolean interact);
	
	InstanceType getInstanceType();
}