package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.Weapon;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class OpChangeWeaponSkillCondition implements ISkillCondition
{
	public OpChangeWeaponSkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final Weapon weaponItem = caster.getActiveWeaponItem();
		if (weaponItem == null)
		{
			return false;
		}
		
		if (weaponItem.getChangeWeaponId() == 0)
		{
			return false;
		}
		
		if (caster.asPlayer().hasItemRequest())
		{
			return false;
		}
		return true;
	}
}
