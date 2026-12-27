package org.emrgcore.gameserver.model.cubic.conditions;

import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.cubic.Cubic;

public interface ICubicCondition
{
	boolean test(Cubic cubic, Creature owner, WorldObject target);
}
