package handlers.targethandlers.affectobject;

import org.emrgcore.gameserver.handler.IAffectObjectHandler;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.targets.AffectObject;

public class ObjectDeadNpcBody implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		if (creature == target)
		{
			return false;
		}
		return target.isNpc() && target.isDead();
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.OBJECT_DEAD_NPC_BODY;
	}
}
