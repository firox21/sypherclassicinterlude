package handlers.targethandlers.affectscope;

import java.util.function.Consumer;

import org.syphercore.gameserver.handler.IAffectScopeHandler;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.AffectScope;

/**
 * TODO: Wyvern affect scope.
 */
public class WyvernScope implements IAffectScopeHandler
{
	@Override
	public void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action)
	{
		// TODO Unknown affect scope.
	}
	
	@Override
	public Enum<AffectScope> getAffectScopeType()
	{
		return AffectScope.WYVERN_SCOPE;
	}
}
