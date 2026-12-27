package org.emrgcore.gameserver.model.cubic;

import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.cubic.conditions.ICubicCondition;

public interface ICubicConditionHolder
{
	boolean validateConditions(Cubic cubic, Creature owner, WorldObject target);
	
	void addCondition(ICubicCondition condition);
}
