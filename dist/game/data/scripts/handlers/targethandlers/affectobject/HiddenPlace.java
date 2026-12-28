package handlers.targethandlers.affectobject;

import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.targets.AffectObject;

public class HiddenPlace implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		// TODO: What is this?
		return false;
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.HIDDEN_PLACE;
	}
}
