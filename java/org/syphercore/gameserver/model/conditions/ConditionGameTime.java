package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.taskmanager.GameTimeTaskManager;

/**
 * The Class ConditionGameTime.
 */
public class ConditionGameTime extends Condition
{
	private final boolean _required;
	
	/**
	 * Instantiates a new condition game time.
	 * @param required the required
	 */
	public ConditionGameTime(boolean required)
	{
		_required = required;
	}
	
	/**
	 * Test impl.
	 * @return true, if successful
	 */
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return GameTimeTaskManager.getInstance().isNight() == _required;
	}
}
