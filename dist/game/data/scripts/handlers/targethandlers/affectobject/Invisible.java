package handlers.targethandlers.affectobject;

import org.emrgcore.gameserver.handler.IAffectObjectHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.targets.AffectObject;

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
