package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.Weapon;
import org.syphercore.gameserver.model.skill.Skill;

public class ConditionUsingSlotType extends Condition
{
	private final int _mask;
	
	public ConditionUsingSlotType(int mask)
	{
		_mask = mask;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if ((effector == null) || !effector.isPlayer())
		{
			return false;
		}
		
		final Weapon activeWeapon = effector.getActiveWeaponItem();
		if (activeWeapon == null)
		{
			return false;
		}
		
		return (activeWeapon.getBodyPart() & _mask) != 0;
	}
}
