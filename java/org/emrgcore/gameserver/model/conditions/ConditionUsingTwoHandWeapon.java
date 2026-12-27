package org.emrgcore.gameserver.model.conditions;

import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.skill.Skill;

public class ConditionUsingTwoHandWeapon extends Condition
{
	private final boolean _value;
	
	public ConditionUsingTwoHandWeapon(boolean value)
	{
		_value = value;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if ((effected == null) || !effected.isPlayer())
		{
			return false;
		}
		
		final ItemTemplate weapon = effected.getActiveWeaponItem();
		if (weapon != null)
		{
			if (_value)
			{
				return (weapon.getBodyPart() & ItemTemplate.SLOT_LR_HAND) != 0;
			}
			
			return (weapon.getBodyPart() & ItemTemplate.SLOT_LR_HAND) == 0;
		}
		
		return false;
	}
}
