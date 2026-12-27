package org.emrgcore.gameserver.handler;

import java.util.function.Consumer;

import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.skill.Skill;
import org.emrgcore.gameserver.model.skill.targets.AffectScope;

public interface IAffectScopeHandler
{
	void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action);
	
	Enum<AffectScope> getAffectScopeType();
}
