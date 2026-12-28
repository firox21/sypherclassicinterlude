package handlers.skillconditionhandlers;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.skill.ISkillCondition;
import org.syphercore.gameserver.model.skill.Skill;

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