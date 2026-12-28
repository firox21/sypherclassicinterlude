package org.syphercore.gameserver.model.ranking;

import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.data.xml.ClassListData;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.holders.ClassInfoHolder;

/**
 * @date April 15, 2026
 */
public class RankerTemplate {
	private final String name;
	private final String extraName;
	private final int clanId;
	private final int classId;
	private final int valueCount;
	private final int secondaryValue;

	public RankerTemplate(final String name, final int clanId, final int classId, final int valueCount) {
		this(name, clanId, classId, valueCount, 0, "");
	}

	public RankerTemplate(final String name, final int clanId, final int classId, final int valueCount, final int secondaryValue) {
		this(name, clanId, classId, valueCount, secondaryValue, "");
	}

	public RankerTemplate(final String name, final int clanId, final int classId, final int valueCount, final int secondaryValue, final String extraName) {
		this.name = name;
		this.extraName = extraName;
		this.clanId = clanId;
		this.classId = classId;
		this.valueCount = valueCount;
		this.secondaryValue = secondaryValue;
	}

	public final String getName() {
		return name;
	}

	public final String getExtraName() {
		return extraName;
	}

	public final int getClanId() {
		return clanId;
	}

	public final String getClanName() {
		final Clan clan = ClanTable.getInstance().getClan(clanId);
		return clan == null ? "-" : clan.getName();
	}

	public final int getClassId() {
		return classId;
	}

	public final String getClassName() {
		final ClassInfoHolder cid = ClassListData.getInstance().getClass(classId);
		return cid == null ? "-" : cid.getClassName();
	}

	public final int getValueCount() {
		return valueCount;
	}

	public final int getSecondaryValue() {
		return secondaryValue;
	}

	public @Override final String toString() {
		return "RankerTemplate{" + "name='" + name + '\'' + ", clanId=" + clanId + ", classId=" + classId + ", valueCount=" + valueCount + '}';
	}
}