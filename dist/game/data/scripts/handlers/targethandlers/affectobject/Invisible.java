package handlers.targethandlers.affectobject;

import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.targets.AffectObject;

/**
 * Invisible affect object implementation.
 */
public class Invisible implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		return target.isInvisible();
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.INVISIBLE;
	}
}
