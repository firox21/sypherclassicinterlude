package org.syphercore.gameserver.model;

import org.syphercore.Config;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.model.item.ItemTemplate;

public class SeedTemplate {
	private final int _seedId;
	private final int _cropId; // crop type
	private final int _level; // seed level
	private final int _matureId; // mature crop type
	private final int _reward1;
	private final int _reward2;
	private final int _castleId; // id of manor (castle id) where seed can be farmed
	private final boolean _isAlternative;
	private final int _limitSeeds;
	private final int _limitCrops;
	private final int _seedReferencePrice;
	private final int _cropReferencePrice;

	public SeedTemplate(final StatSet set) {
		_cropId = set.getInt("id");
		_seedId = set.getInt("seedId");
		_level = set.getInt("level");
		_matureId = set.getInt("mature_Id");
		_reward1 = set.getInt("reward1");
		_reward2 = set.getInt("reward2");
		_castleId = set.getInt("castleId");
		_isAlternative = set.getBoolean("alternative");
		_limitCrops = set.getInt("limit_crops");
		_limitSeeds = set.getInt("limit_seed");
		// Set prices
		ItemTemplate item = ItemData.getInstance().getTemplate(_cropId);
		_cropReferencePrice = item != null ? item.getReferencePrice() : 1;
		item = ItemData.getInstance().getTemplate(_seedId);
		_seedReferencePrice = item != null ? item.getReferencePrice() : 1;
	}

	public final int getCastleId() {
		return _castleId;
	}

	public final int getSeedId() {
		return _seedId;
	}

	public final int getCropId() {
		return _cropId;
	}

	public final int getMatureId() {
		return _matureId;
	}

	public final int getReward(final int type) {
		return type == 1 ? _reward1 : _reward2;
	}

	public final int getLevel() {
		return _level;
	}

	public final boolean isAlternative() {
		return _isAlternative;
	}

	public final int getSeedLimit() {
		return _limitSeeds * Config.RATE_DROP_MANOR;
	}

	public final int getCropLimit() {
		return _limitCrops * Config.RATE_DROP_MANOR;
	}

	public final int getSeedReferencePrice() {
		return _seedReferencePrice;
	}

	public final int getSeedMaxPrice() {
		return _seedReferencePrice * 10;
	}

	public final int getSeedMinPrice() {
		return (int) (_seedReferencePrice * 0.6);
	}

	public final int getCropReferencePrice() {
		return _cropReferencePrice;
	}

	public final int getCropMaxPrice() {
		return _cropReferencePrice * 10;
	}

	public final int getCropMinPrice() {
		return (int) (_cropReferencePrice * 0.6);
	}

	public @Override final String toString() {
		return String.format("SeedData [_id=%s, _level=%s, _crop=%s, _mature=%s, _type1=%s, _type2=%s, _manorId=%s, _isAlternative=%s, _limitSeeds=%s, _limitCrops=%s]", _seedId, _level, _cropId, _matureId, _reward1, _reward2, _castleId, _isAlternative, _limitSeeds, _limitCrops);
	}
}