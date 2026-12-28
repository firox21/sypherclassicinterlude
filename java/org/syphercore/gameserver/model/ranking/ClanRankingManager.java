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
public class ClanRankingManager extends AbstractRankingManager {
	private static final String LOAD_FROM_DB = "SELECT c.clan_id, c.clan_name, c.clan_level, c.reputation_score, ch.char_name AS leader_name " + "FROM clan_data c " + "LEFT JOIN characters ch ON ch.charId = c.leader_id "
		+ "WHERE c.clan_level >= ? AND ch.accesslevel = 0 ORDER BY c.clan_level DESC, c.reputation_score DESC";

	public static final ClanRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final ClanRankingManager INSTANCE = new ClanRankingManager();
	}

	protected @Override void loadFromDb() {
		rankers.putAll(loadIntoMap());
	}

	protected @Override final Map<Integer, RankerTemplate> loadIntoMap() {
		final Map<Integer, RankerTemplate> out = new HashMap<>();
		try(final Connection con = DatabaseFactory.getConnection();
			final PreparedStatement ps = con.prepareStatement(LOAD_FROM_DB)) {
			ps.setInt(1, Config.CLAN_RANKING_MIN_LEVEL);
			try(final ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					final int clanId = rs.getInt("clan_id");
					final String clanName = rs.getString("clan_name");
					final int clanLevel = rs.getInt("clan_level");
					final int reputation = rs.getInt("reputation_score");
					final String leaderName = rs.getString("leader_name");
					out.put(clanId, new RankerTemplate(clanName, clanId, 0, clanLevel, reputation, leaderName != null ? leaderName : "-"));
				}
			}
		} catch (final SQLException e) {
			LOGGER.warning("Error loading clan ranking: " + e.getMessage());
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
			final int lvlCmp = Integer.compare(b.getValueCount(), a.getValueCount());
			return lvlCmp != 0 ? lvlCmp : Integer.compare(b.getSecondaryValue(), a.getSecondaryValue());
		}).toList();
		final int offset = (page - 1) * perPage;
		if (offset >= sorted.size())
			return Collections.emptyList();
		return sorted.subList(offset, Math.min(offset + perPage, sorted.size()));
	}

	public final List<RankerTemplate> getTopRankers() {
		return getTopRankers(Config.CLAN_RANKING_PER_PAGE);
	}
}