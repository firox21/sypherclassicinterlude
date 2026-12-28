package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

public class ConditionPlayerInInstance extends Condition
{
	public boolean _inInstance;
	
	public ConditionPlayerInInstance(boolean inInstance)
	{
		_inInstance = inInstance;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if (effector.asPlayer() == null)
		{
			return false;
		}
		
		return (effector.getInstanceId() == 0) ? !_inInstance : _inInstance;
	}
}
