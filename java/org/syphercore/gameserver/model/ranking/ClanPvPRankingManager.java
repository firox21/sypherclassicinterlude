package org.syphercore.gameserver.model.ranking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;

/**
 * @date April 18, 2026
 */
public class ClanPvPRankingManager extends AbstractRankingManager {
	private static final String LOAD_FROM_DB = "SELECT * FROM ("
		+ "SELECT c.clan_id, c.clan_name, c.clan_level, ch.char_name AS leader_name, "
		+ "COALESCE((SELECT CAST(cv.val AS UNSIGNED) FROM clan_variables cv WHERE cv.clanId = c.clan_id AND cv.var = 'CLAN_PVP_COUNT' LIMIT 1), 0) AS pvp_count "
		+ "FROM clan_data c "
		+ "LEFT JOIN characters ch ON ch.charId = c.leader_id "
		+ "WHERE ch.accesslevel = 0 AND c.clan_level >= ?"
		+ ") t WHERE t.pvp_count >= ?";

	public static final ClanPvPRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final ClanPvPRankingManager INSTANCE = new ClanPvPRankingManager();
	}

	protected @Override void loadFromDb() {
		rankers.putAll(loadIntoMap());
	}

	protected @Override final Map<Integer, RankerTemplate> loadIntoMap() {
		final Map<Integer, RankerTemplate> out = new HashMap<>();
		try (final Connection con = DatabaseFactory.getConnection();
			final PreparedStatement ps = con.prepareStatement(LOAD_FROM_DB)) {
			ps.setInt(1, Config.CLAN_PVP_RANKING_MIN_LEVEL);
			ps.setInt(2, Config.CLAN_PVP_RANKING_MIN_PVP);
			try(final ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					final int clanId = rs.getInt("clan_id");
					final String clanName = rs.getString("clan_name");
					final int clanLevel = rs.getInt("clan_level");
					final String leaderName = rs.getString("leader_name");
					final int pvpCount = rs.getInt("pvp_count");
					out.put(clanId, new RankerTemplate(clanName, clanId, 0, pvpCount, clanLevel, leaderName != null ? leaderName : "-"));
				}
			}
		} catch (final SQLException e) {
			LOGGER.warning("Error loading clan pvp ranking: " + e.getMessage());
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

	public @Override final List<RankerTemplate> getRankersForPage(final int page, final int perPage) {
		final List<RankerTemplate> sorted = rankers.values().stream().sorted((a, b) -> {
			final int pvpCmp = Integer.compare(b.getValueCount(), a.getValueCount());
			return pvpCmp != 0 ? pvpCmp : Integer.compare(b.getSecondaryValue(), a.getSecondaryValue());
		}).toList();
		final int offset = (page - 1) * perPage;
		if (offset >= sorted.size())
			return Collections.emptyList();
		return sorted.subList(offset, Math.min(offset + perPage, sorted.size()));
	}
}