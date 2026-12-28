package handlers.targethandlers.affectobject;

import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.targets.AffectObject;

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
