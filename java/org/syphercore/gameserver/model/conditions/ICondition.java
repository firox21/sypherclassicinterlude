package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;

public interface ICondition
{
	boolean test(Creature creature, WorldObject object);
}
