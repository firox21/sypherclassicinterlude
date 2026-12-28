package org.syphercore.gameserver.model.item.type;

/**
 * Armor Type enumerated.
 */
public enum ArmorType implements ItemType {
	NONE,
	LIGHT,
	HEAVY,
	MAGIC,
	SIGIL,
	SHIELD,
	COSTUME;

	final int _mask;

	ArmorType() {
		_mask = 1 << (ordinal() + WeaponType.values().length);
	}

	public @Override final int mask() {
		return _mask;
	}
}