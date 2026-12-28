package org.syphercore.gameserver.model.item;

import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.item.type.ArmorType;

/**
 * @date April 24, 2026
 */
public class CostumeItem extends Armor {
	private int costumeId;

	public CostumeItem(final StatSet set) {
		super(set);
		costumeId = set.getInt("costume_id", -1);
	}

	public @Override void set(final StatSet set) {
		super.set(set);
		costumeId = set.getInt("costume_id", -1);
	}

	public final int getCostumeId() {
		return costumeId;
	}

	public @Override final ArmorType getItemType() {
		return ArmorType.COSTUME;
	}

	public @Override final int getItemMask() {
		return ArmorType.COSTUME.mask();
	}

	public @Override final boolean isArmor() {
		return true;
	}
}