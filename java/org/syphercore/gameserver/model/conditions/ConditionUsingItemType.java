package org.syphercore.gameserver.model.conditions;

import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.item.type.ArmorType;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.skill.Skill;

/**
 * The Class ConditionUsingItemType.
 */
public class ConditionUsingItemType extends Condition
{
	private final boolean _armor;
	private final int _mask;
	
	/**
	 * Instantiates a new condition using item type.
	 * @param mask the mask
	 */
	public ConditionUsingItemType(int mask)
	{
		_mask = mask;
		_armor = (_mask & (ArmorType.MAGIC.mask() | ArmorType.LIGHT.mask() | ArmorType.HEAVY.mask())) != 0;
	}
	
	@Override
	public boolean testImpl(Creature effector, Creature effected, Skill skill, ItemTemplate item)
	{
		if (effector == null)
		{
			return false;
		}
		
		if (!effector.isPlayer())
		{
			return !_armor && ((_mask & effector.getAttackType().mask()) != 0);
		}
		
		final Inventory inv = effector.getInventory();
		if (_armor)
		{
			
			final Item chest = inv.getPaperdollItem(Inventory.PAPERDOLL_CHEST);
			final Item legs = inv.getPaperdollItem(Inventory.PAPERDOLL_LEGS);
			
			if ((chest == null) && (legs == null))
			{
				return (ArmorType.NONE.mask() & _mask) == ArmorType.NONE.mask();
			}
			
			if ((chest != null) && (legs == null))
			{
				final int chestMask1 = chest.getTemplate().getItemMask();
				final int chestBodyPart = chest.getTemplate().getBodyPart();
				if (chestBodyPart == ItemTemplate.SLOT_FULL_ARMOR)
				{
					return (_mask & chestMask1) != 0;
				}
				
				return (ArmorType.NONE.mask() & _mask) == ArmorType.NONE.mask();
			}
			
			if ((chest != null) && (legs != null))
			{
				final int chestMask = chest.getTemplate().getItemMask();
				final int legMask = legs.getTemplate().getItemMask();
				
				if (chestMask == legMask)
				{
					return (_mask & chestMask) != 0;
				}
				
				return (ArmorType.NONE.mask() & _mask) == ArmorType.NONE.mask();
			}
		}
		
		return (_mask & inv.getWearedMask()) != 0;
	}
}
