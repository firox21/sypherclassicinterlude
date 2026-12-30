package org.syphercore.gameserver.model.actor.appearance;

import org.syphercore.gameserver.enums.Sex;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.zone.type.CustomPvpZone;

public class PlayerAppearance {
	public static final int DEFAULT_TITLE_COLOR = 0xECF9A2;

	private Player _owner;
	private byte _face;
	private byte _hairColor;
	private byte _hairStyle;
	private boolean _isFemale;

	/** The current visible name of this player, not necessarily the real one */
	private String _visibleName;

	/** The current visible title of this player, not necessarily the real one */
	private String _visibleTitle;

	/** The default name color is 0xFFFFFF. */
	private int _nameColor = 0xFFFFFF;

	/** The default title color is 0xECF9A2. */
	private int _titleColor = DEFAULT_TITLE_COLOR;

	private int _visibleClanId = -1;
	private int _visibleClanCrestId = -1;
	private int _visibleClanLargeCrestId = -1;
	private int _visibleAllyId = -1;
	private int _visibleAllyCrestId = -1;

	public PlayerAppearance(final byte face, final byte hColor, final byte hStyle, final boolean isFemale) {
		_face = face;
		_hairColor = hColor;
		_hairStyle = hStyle;
		_isFemale = isFemale;
	}

	public void setVisibleName(final String visibleName) {
		_visibleName = visibleName;
	}

	public final String getVisibleName() {
		if (_visibleName == null)
			return _owner.getName();
		return _visibleName;
	}

	public void setVisibleTitle(final String visibleTitle) {
		_visibleTitle = visibleTitle;
	}

	public final String getVisibleTitle() {
		if (_visibleTitle == null)
			return _owner.getTitle();
		return _visibleTitle;
	}

	public final byte getFace() {
		return _face;
	}

	public void setFace(final int value) {
		_face = (byte) value;
	}

	public final byte getHairColor() {
		return _hairColor;
	}

	public void setHairColor(final int value) {
		_hairColor = (byte) value;
	}

	public final byte getHairStyle() {
		return _hairStyle;
	}

	public void setHairStyle(final int value) {
		_hairStyle = (byte) value;
	}

	public final boolean isFemale() {
		return _isFemale;
	}

	public void setFemale() {
		_isFemale = true;
	}

	public void setMale() {
		_isFemale = false;
	}

	public final Sex getSexType() {
		return _isFemale ? Sex.FEMALE : Sex.MALE;
	}

	public int getNameColor() {
		if (_owner.isInCustomPvpZone())
			return CustomPvpZone.COMBAT_NAME_GREEN;
		// Yellow while the auto macro runs. Colors are 0xBBGGRR.
		return _owner.isAutoMacroActive() && !_owner.isInOfflineMode() ? 0x00FFFF : _nameColor;
	}

	public void setNameColor(final int nameColor) {
		if (nameColor < 0)
			return;
		_nameColor = nameColor;
	}

	public void setNameColor(final int red, final int green, final int blue) {
		_nameColor = (red & 0xFF) + ((green & 0xFF) << 8) + ((blue & 0xFF) << 16);
	}

	public final int getTitleColor() {
		return _owner.isInCustomPvpZone() ? CustomPvpZone.COMBAT_NAME_GREEN : _titleColor;
	}

	public void setTitleColor(final int titleColor) {
		if (titleColor < 0)
			return;
		_titleColor = titleColor;
	}

	public void setTitleColor(final int red, final int green, final int blue) {
		_titleColor = (red & 0xFF) + ((green & 0xFF) << 8) + ((blue & 0xFF) << 16);
	}

	public void setOwner(final Player owner) {
		_owner = owner;
	}

	public final Player getOwner() {
		return _owner;
	}

	public final int getVisibleClanId() {
		return _visibleClanId != -1 ? _visibleClanId : _owner.isCursedWeaponEquipped() ? 0 : _owner.getClanId();
	}

	public final int getVisibleClanCrestId() {
		return _visibleClanCrestId != -1 ? _visibleClanCrestId : _owner.isCursedWeaponEquipped() ? 0 : _owner.getClanCrestId();
	}

	public final int getVisibleClanLargeCrestId() {
		return _visibleClanLargeCrestId != -1 ? _visibleClanLargeCrestId : _owner.isCursedWeaponEquipped() ? 0 : _owner.getClanCrestLargeId();
	}

	public final int getVisibleAllyId() {
		return _visibleAllyId != -1 ? _visibleAllyId : _owner.isCursedWeaponEquipped() ? 0 : _owner.getAllyId();
	}

	public final int getVisibleAllyCrestId() {
		return _visibleAllyCrestId != -1 ? _visibleAllyCrestId : _owner == null || _owner.isCursedWeaponEquipped() ? 0 : _owner.getAllyCrestId();
	}

	public void setVisibleClanData(final int clanId, final int clanCrestId, final int clanLargeCrestId, final int allyId, final int allyCrestId) {
		_visibleClanId = clanId;
		_visibleClanCrestId = clanCrestId;
		_visibleClanLargeCrestId = clanLargeCrestId;
		_visibleAllyId = allyId;
		_visibleAllyCrestId = allyCrestId;
	}
}