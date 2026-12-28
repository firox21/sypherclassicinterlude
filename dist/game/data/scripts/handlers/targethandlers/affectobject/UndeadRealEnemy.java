package handlers.targethandlers.affectobject;

import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.targets.AffectObject;

/**
 * Undead enemy npc affect object implementation.
 */
public class UndeadRealEnemy implements IAffectObjectHandler
{
	@Override
	public boolean checkAffectedObject(Creature creature, Creature target)
	{
		// You are not an enemy of yourself.
		if (creature == target)
		{
			return false;
		}
		return target.isUndead() && target.isAutoAttackable(creature);
	}
	
	@Override
	public Enum<AffectObject> getAffectObjectType()
	{
		return AffectObject.UNDEAD_REAL_ENEMY;
	}
}
