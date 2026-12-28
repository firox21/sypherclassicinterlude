package org.syphercore.gameserver.model;

import org.syphercore.gameserver.model.itemcontainer.PlayerInventory;
import org.syphercore.gameserver.model.variables.PlayerVariables;

/**
 * Used to Store data sent to Client for Character.<br>
 * Selection screen.
 * 
 */
public class CharSelectInfoPackage {
	private String _name;
	private int _objectId = 0;
	private long _exp = 0;
	private long _sp = 0;
	private int _clanId = 0;
	private int _race = 0;
	private int _classId = 0;
	private int _baseClassId = 0;
	private long _deleteTimer = 0;
	private long _lastAccess = 0;
	private int _face = 0;
	private int _hairStyle = 0;
	private int _hairColor = 0;
	private int _sex = 0;
	private int _level = 1;
	private int _maxHp = 0;
	private double _currentHp = 0;
	private int _maxMp = 0;
	private double _currentMp = 0;
	private final int[][] _paperdoll;
	private int _reputation = 0;
	private int _pkKills = 0;
	private int _pvpKills = 0;
	private VariationInstance _augmentation;
	private int _x = 0;
	private int _y = 0;
	private int _z = 0;
	private String _htmlPrefix = null;
	private boolean _isGood = false;
	private boolean _isEvil = false;
	private int _vitalityPoints = 0;
	private int _accessLevel = 0;
	private boolean _isNoble;
	private final PlayerVariables _vars;

	/**
	 * Constructor for CharSelectInfoPackage.
	 * 
	 * @param objectId character object Id.
	 * @param name the character's name.
	 */
	public CharSelectInfoPackage(final int objectId, final String name) {
		setObjectId(objectId);
		_name = name;
		_paperdoll = PlayerInventory.restoreVisibleInventory(objectId);
		_vars = new PlayerVariables(_objectId);
	}

	/**
	 * @return the character object Id.
	 */
	public int getObjectId() {
		return _objectId;
	}

	public void setObjectId(final int objectId) {
		_objectId = objectId;
	}

	/**
	 * @return the character's access level.
	 */
	public int getAccessLevel() {
		return _accessLevel;
	}

	/**
	 * @param level the character's access level to be set.
	 */
	public void setAccessLevel(final int level) {
		_accessLevel = level;
	}

	public boolean isGood() {
		return _isGood;
	}

	public void setGood() {
		_isGood = true;
		_isEvil = false;
	}

	public boolean isEvil() {
		return _isEvil;
	}

	public void setEvil() {
		_isGood = false;
		_isEvil = true;
	}

	public int getClanId() {
		return _clanId;
	}

	public void setClanId(final int clanId) {
		_clanId = clanId;
	}

	public int getClassId() {
		return _classId;
	}

	public int getBaseClassId() {
		return _baseClassId;
	}

	public void setClassId(final int classId) {
		_classId = classId;
	}

	public void setBaseClassId(final int baseClassId) {
		_baseClassId = baseClassId;
	}

	public double getCurrentHp() {
		return _currentHp;
	}

	public void setCurrentHp(final double currentHp) {
		_currentHp = currentHp;
	}

	public double getCurrentMp() {
		return _currentMp;
	}

	public void setCurrentMp(final double currentMp) {
		_currentMp = currentMp;
	}

	public long getDeleteTimer() {
		return _deleteTimer;
	}

	public void setDeleteTimer(final long deleteTimer) {
		_deleteTimer = deleteTimer;
	}

	public long getLastAccess() {
		return _lastAccess;
	}

	public void setLastAccess(final long lastAccess) {
		_lastAccess = lastAccess;
	}

	public long getExp() {
		return _exp;
	}

	public void setExp(final long exp) {
		_exp = exp;
	}

	public int getFace() {
		return _vars.getInt("visualFaceId", _face);
	}

	public void setFace(final int face) {
		_face = face;
	}

	public int getHairColor() {
		return _vars.getInt("visualHairColorId", _hairColor);
	}

	public void setHairColor(final int hairColor) {
		_hairColor = hairColor;
	}

	public int getHairStyle() {
		return _vars.getInt("visualHairId", _hairStyle);
	}

	public void setHairStyle(final int hairStyle) {
		_hairStyle = hairStyle;
	}

	public int getPaperdollObjectId(final int slot) {
		return _paperdoll[slot][0];
	}

	public int getPaperdollItemId(final int slot) {
		return _paperdoll[slot][1];
	}

	public int getPaperdollItemVisualId(final int slot) {
		return _paperdoll[slot][3];
	}

	public int getLevel() {
		return _level;
	}

	public void setLevel(final int level) {
		_level = level;
	}

	public int getMaxHp() {
		return _maxHp;
	}

	public void setMaxHp(final int maxHp) {
		_maxHp = maxHp;
	}

	public int getMaxMp() {
		return _maxMp;
	}

	public void setMaxMp(final int maxMp) {
		_maxMp = maxMp;
	}

	public String getName() {
		return _name;
	}

	public void setName(final String name) {
		_name = name;
	}

	public int getRace() {
		return _race;
	}

	public void setRace(final int race) {
		_race = race;
	}

	public int getSex() {
		return _sex;
	}

	public void setSex(final int sex) {
		_sex = sex;
	}

	public long getSp() {
		return _sp;
	}

	public void setSp(final long sp) {
		_sp = sp;
	}

	public int getEnchantEffect(final int slot) {
		return _paperdoll[slot][2];
	}

	public void setReputation(final int reputation) {
		_reputation = reputation;
	}

	public int getReputation() {
		return _reputation;
	}

	public void setAugmentation(final VariationInstance augmentation) {
		_augmentation = augmentation;
	}

	public VariationInstance getAugmentation() {
		return _augmentation;
	}

	public void setPkKills(final int pkKills) {
		_pkKills = pkKills;
	}

	public int getPkKills() {
		return _pkKills;
	}

	public void setPvPKills(final int pvpKills) {
		_pvpKills = pvpKills;
	}

	public int getPvPKills() {
		return _pvpKills;
	}

	public int getX() {
		return _x;
	}

	public int getY() {
		return _y;
	}

	public int getZ() {
		return _z;
	}

	public void setX(final int x) {
		_x = x;
	}

	public void setY(final int y) {
		_y = y;
	}

	public void setZ(final int z) {
		_z = z;
	}

	public String getHtmlPrefix() {
		return _htmlPrefix;
	}

	public void setHtmlPrefix(final String s) {
		_htmlPrefix = s;
	}

	public void setVitalityPoints(final int points) {
		_vitalityPoints = points;
	}

	public int getVitalityPoints() {
		return _vitalityPoints;
	}

	public boolean isHairAccessoryEnabled() {
		return _vars.getBoolean(PlayerVariables.HAIR_ACCESSORY_VARIABLE_NAME, true);
	}

	public int getVitalityItemsUsed() {
		return _vars.getInt(PlayerVariables.VITALITY_ITEMS_USED_VARIABLE_NAME, 0);
	}

	public boolean isNoble() {
		return _isNoble;
	}

	public void setNoble(final boolean noble) {
		_isNoble = noble;
	}
}
