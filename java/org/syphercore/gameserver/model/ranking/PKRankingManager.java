package org.syphercore.gameserver.model.ranking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;

/**
 * @date April 17, 2026
 */
public class PKRankingManager extends AbstractRankingManager {
	private static final String LOAD_FROM_DB = "SELECT charId, char_name, clanid, base_class, pkkills FROM characters WHERE level >= ? AND accesslevel=0 ORDER BY pkkills DESC";

	public static final PKRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final PKRankingManager INSTANCE = new PKRankingManager();
	}

	protected @Override void loadFromDb() {
		rankers.putAll(loadIntoMap());
	}

	protected @Override final Map<Integer, RankerTemplate> loadIntoMap() {
		final Map<Integer, RankerTemplate> out = new HashMap<>();
		try(final Connection con = DatabaseFactory.getConnection();
			final PreparedStatement ps = con.prepareStatement(LOAD_FROM_DB)) {
			ps.setInt(1, Config.PK_RANKING_MIN_LEVEL);
			try(final ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					final int charId = rs.getInt("charId");
					final String charName = rs.getString("char_name");
					final int clanId = rs.getInt("clanid");
					final int classId = rs.getInt("base_class");
					final int pkkills = rs.getInt("pkkills");
					out.put(charId, new RankerTemplate(charName, clanId, classId, pkkills));
				}
			}
		} catch (final SQLException e) {
			LOGGER.warning("Error loading PK ranking: " + e.getMessage());
		}
		return out;
	}

	protected @Override void doReCalcRanks() {
		final Map<Integer, RankerTemplate> newRankers = loadIntoMap();
		if (!newRankers.equals(rankers)) {
			rankers.clear();
			rankers.putAll(newRankers);
		}
	}

	public final List<RankerTemplate> getTopRankers() {
		return getTopRankers(Config.PK_RANKING_PER_PAGE);
	}
}