package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * The Class ConditionInventory.
 */
public abstract class ConditionInventory extends Condition
{
	protected final int _slot;
	
	/**
	 * Instantiates a new condition inventory.
	 * @param slot the slot
	 */
	public ConditionInventory(int slot)
	{
		_slot = slot;
	}
	
	/**
	 * Test impl.
	 * @return true, if successful
	 */
	@Override
	public abstract boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item);
}
