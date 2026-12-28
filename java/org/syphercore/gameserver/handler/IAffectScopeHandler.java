package org.syphercore.gameserver.handler;

import java.util.function.Consumer;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.skill.targets.AffectScope;

public interface IAffectScopeHandler
{
	void forEachAffected(Creature creature, WorldObject target, Skill skill, Consumer<? super WorldObject> action);
	
	Enum<AffectScope> getAffectScopeType();
}
