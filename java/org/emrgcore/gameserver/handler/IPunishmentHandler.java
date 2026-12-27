package org.emrgcore.gameserver.handler;

import java.util.logging.Logger;

import org.emrgcore.gameserver.model.punishment.PunishmentTask;
import org.emrgcore.gameserver.model.punishment.PunishmentType;

public interface IPunishmentHandler
{
	Logger LOGGER = Logger.getLogger(IPunishmentHandler.class.getName());
	
	void onStart(PunishmentTask task);
	
	void onEnd(PunishmentTask task);
	
	PunishmentType getType();
}
