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
 * @date April 15, 2026
 */
public class PvPRankingManager extends AbstractRankingManager {
	private static final String LOAD_FROM_DB = "SELECT charId, char_name, clanid, base_class, pvpkills FROM characters WHERE level >= ? AND accesslevel=0 ORDER BY pvpkills DESC";

	public static final PvPRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final PvPRankingManager INSTANCE = new PvPRankingManager();
	}

	protected @Override void loadFromDb() {
		rankers.putAll(loadIntoMap());
	}

	protected @Override final Map<Integer, RankerTemplate> loadIntoMap() {
		final Map<Integer, RankerTemplate> out = new HashMap<>();
		try(final Connection con = DatabaseFactory.getConnection();
			final PreparedStatement ps = con.prepareStatement(LOAD_FROM_DB)) {
			ps.setInt(1, Config.PVP_RANKING_MIN_LEVEL);
			try(final ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					final int charId = rs.getInt("charId");
					final String charName = rs.getString("char_name");
					final int clanId = rs.getInt("clanid");
					final int classId = rs.getInt("base_class");
					final int pvpKills = rs.getInt("pvpkills");
					out.put(charId, new RankerTemplate(charName, clanId, classId, pvpKills));
				}
			}
		} catch (final SQLException e) {
			LOGGER.warning("Error loading PvP ranking: " + e.getMessage());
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
		return getTopRankers(Config.PVP_RANKING_PER_PAGE);
	}
}