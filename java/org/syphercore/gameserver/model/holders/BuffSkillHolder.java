package org.syphercore.gameserver.model.holders;

/**
 * A container used for schemes buffer.
 */
public class BuffSkillHolder {
	private final int _id;
	private final int _level;
	private final int _price;
	private final String _type;
	private final String _description;
	private final int _bufferAbnormalTime;

	public BuffSkillHolder(final int id, final int level, final int price, final String type, final String description, final int bufferAbnormalTime) {
		_id = id;
		_level = level;
		_price = price;
		_type = type;
		_description = description;
		_bufferAbnormalTime = bufferAbnormalTime;
	}

	public final int getId() {
		return _id;
	}

	public final int getLevel() {
		return _level;
	}

	public final int getPrice() {
		return _price;
	}

	public final String getType() {
		return _type;
	}

	public final String getDescription() {
		return _description;
	}

	public final int getBufferAbnormalTime() {
		return _bufferAbnormalTime;
	}
}