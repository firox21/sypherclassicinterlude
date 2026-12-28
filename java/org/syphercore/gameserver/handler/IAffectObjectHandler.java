package org.syphercore.gameserver.handler;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.targets.AffectObject;

public interface IAffectObjectHandler
{
	/**
	 * Checks if the rules for the given affect object type are accepted or not.
	 * @param creature
	 * @param target
	 * @return {@code true} if target should be accepted, {@code false} otherwise
	 **/
	boolean checkAffectedObject(Creature creature, Creature target);
	
	Enum<AffectObject> getAffectObjectType();
}
