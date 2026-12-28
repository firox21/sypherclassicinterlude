package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.type.ArmorType;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

public class EquipSigilSkillCondition implements ISkillCondition
{
	public EquipSigilSkillCondition(StatSet params)
	{
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		final ItemTemplate sigil = caster.getSecondaryWeaponItem();
		return (sigil != null) && (sigil.getItemType() == ArmorType.SIGIL);
	}
}
