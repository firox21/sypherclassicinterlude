package handlers.skillconditionhandlers;

import org.emrgcore.gameserver.model.StatSet;
import org.emrgcore.gameserver.model.WorldObject;
import org.emrgcore.gameserver.model.actor.Creature;
import org.emrgcore.gameserver.model.item.instance.Item;
import org.emrgcore.gameserver.model.itemcontainer.Inventory;
import org.emrgcore.gameserver.model.skill.ISkillCondition;
import org.emrgcore.gameserver.model.skill.Skill;

public class EquippedCloakEnchantSkillCondition implements ISkillCondition
{
	private final int _amount;
	
	public EquippedCloakEnchantSkillCondition(StatSet params)
	{
		_amount = params.getInt("amount", 0);
	}
	
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if ((caster == null) || !caster.isPlayer())
		{
			return false;
		}
		
		final Item cloak = caster.getInventory().getPaperdollItem(Inventory.PAPERDOLL_CLOAK);
		if (cloak == null)
		{
			return false;
		}
		
		return cloak.getEnchantLevel() >= _amount;
	}
}