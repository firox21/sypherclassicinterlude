package org.syphercore.gameserver.handler;

import java.util.logging.Logger;

import org.syphercore.gameserver.model.punishment.PunishmentTask;
import org.syphercore.gameserver.model.punishment.PunishmentType;

public interface IPunishmentHandler
{
	Logger LOGGER = Logger.getLogger(IPunishmentHandler.class.getName());
	
	void onStart(PunishmentTask task);
	
	void onEnd(PunishmentTask task);
	
	PunishmentType getType();
}
