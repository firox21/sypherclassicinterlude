package handlers.targethandlers.affectobject;

import org.emrgcore.gameserver.handler.IAffectObjectHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.targets.AffectObject;

public class All implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		return true;
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.ALL;
	}
}
