package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;

public interface ICondition
{
	boolean test(Creature creature, WorldObject object);
}
