package org.emrgcore.gameserver.enums;

import org.emrgcore.gameserver.model.item.Armor;
import org.emrgcore.gameserver.model.item.ItemTemplate;
import org.emrgcore.gameserver.model.item.Weapon;

public enum CrystallizationType
{
	NONE,
	WEAPON,
	ARMOR,
	ACCESORY;
	
	public static CrystallizationType getByItem(ItemTemplate item)
	{
		if (item instanceof Weapon)
		{
			return WEAPON;
		}
		if (item instanceof Armor)
		{
			return ARMOR;
		}
		switch (item.getBodyPart())
		{
			case ItemTemplate.SLOT_R_EAR:
			case ItemTemplate.SLOT_L_EAR:
			case ItemTemplate.SLOT_R_FINGER:
			case ItemTemplate.SLOT_L_FINGER:
			case ItemTemplate.SLOT_NECK:
			case ItemTemplate.SLOT_HAIR:
			case ItemTemplate.SLOT_HAIR2:
			case ItemTemplate.SLOT_HAIRALL:
			{
				return ACCESORY;
			}
		}
		
		return NONE;
	}
}
