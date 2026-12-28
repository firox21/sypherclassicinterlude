package handlers.skillconditionhandlers;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.Weapon;
import org.syphercore.gameserver.model.item.type.WeaponType;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class OpTargetWeaponAttackTypeSkillCondition implements ISkillCondition
{
	private final Set<WeaponType> _weaponTypes = EnumSet.noneOf(WeaponType.class);
	
	public OpTargetWeaponAttackTypeSkillCondition(StatSet params)
	{
		final List<String> weaponTypes = params.getList("weaponType", String.class);
		if (weaponTypes != null)
		{
			for (String type : weaponTypes)
			{
				_weaponTypes.add(WeaponType.valueOf(type));
			}
		}
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((target == null) || !target.isCreature())
		{
			return false;
		}
		
		final Creature targetCreature = target.asCreature();
		final Weapon weapon = targetCreature.getActiveWeaponItem();
		if (weapon == null)
		{
			return false;
		}
		
		final WeaponType equippedType = weapon.getItemType();
		for (WeaponType weaponType : _weaponTypes)
		{
			if (weaponType == equippedType)
			{
				return true;
			}
		}
		
		return false;
	}
}
