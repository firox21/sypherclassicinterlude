package handlers.targethandlers.affectscope;

import java.util.function.Consumer;

import org.emrgcore.gameserver.handler.IAffectScopeHandler;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.targets.AffectScope;

/**
 * TODO: Valakas affect scope implementation.
 */
public class ValakasScope implements IAffectScopeHandler
{
	@Override
	public void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action)
	{
		// TODO Unknown affect scope.
	}
	
	@Override
	public Enum<AffectScope> getAffectScopeType()
	{
		return AffectScope.VALAKAS_SCOPE;
	}
}
