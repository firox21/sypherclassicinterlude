package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

/**
 * The Class ConditionPlayerCloakStatus.
 */
public class ConditionPlayerCloakStatus extends Condition
{
	private final boolean _value;
	
	/**
	 * Instantiates a new condition player cloak status.
	 * @param value the value
	 */
	public ConditionPlayerCloakStatus(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		return effector.isPlayer() && (effector.asPlayer().getInventory().canEquipCloak() == _value);
	}
}
