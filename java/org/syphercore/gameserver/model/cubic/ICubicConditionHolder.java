package org.syphercore.gameserver.model.cubic;

import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.cubic.conditions.ICubicCondition;

public interface ICubicConditionHolder
{
	boolean validateConditions(Cubic cubic, Creature owner, WorldObject target);
	
	void addCondition(ICubicCondition condition);
}
