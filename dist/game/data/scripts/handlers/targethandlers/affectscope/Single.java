package handlers.targethandlers.affectscope;

import java.util.function.Consumer;

import org.syphercore.gameserver.handler.AffectObjectHandler;
import org.syphercore.gameserver.handler.IAffectObjectHandler;
import org.syphercore.gameserver.handler.IAffectScopeHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.AffectScope;
import org.syphercore.gameserver.model.skill.targets.TargetType;

/**
 * Single target affect scope implementation.
 */
public class Single implements IAffectScopeHandler
{
	@Override
	public void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action)
	{
		final IAffectObjectHandler affectObject = AffectObjectHandler.getInstance().getHandler(skill.getAffectObject());
		
		if (target.isCreature())
		{
			if (skill.getTargetType() == TargetType.GROUND)
			{
				action.accept(creature); // Return yourself to mark that effects can use your current skill's world position.
			}
			if (((affectObject == null) || affectObject.checkAffectedObject(creature, target.asCreature())))
			{
				action.accept(target); // Return yourself to mark that effects can use your current skill's world position.
			}
		}
		else if (target.isItem())
		{
			action.accept(target); // Return yourself to mark that effects can use your current skill's world position.
		}
	}
	
	@Override
	public Enum<AffectScope> getAffectScopeType()
	{
		return AffectScope.SINGLE;
	}
}
