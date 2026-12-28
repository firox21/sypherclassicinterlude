package org.syphercore.gameserver.model.cubic.conditions;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.cubic.Cubic;

public interface ICubicCondition
{
	boolean test(Cubic cubic, Creature owner, WorldObject target);
}
