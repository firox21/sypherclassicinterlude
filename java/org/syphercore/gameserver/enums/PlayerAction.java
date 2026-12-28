package org.syphercore.gameserver.enums;

public enum PlayerAction {
	ADMIN_COMMAND,
	ADMIN_POINT_PICKING,
	ADMIN_SHOW_TERRITORY,
	MERCENARY_CONFIRM,
	OFFLINE_PLAY,
	AUTO_AUGMENT;

	private final int _mask;

	private PlayerAction() {
		_mask = 1 << ordinal();
	}

	public final int getMask() {
		return _mask;
	}
}
