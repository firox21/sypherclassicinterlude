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
public class OlympiadRankingManager extends AbstractRankingManager {
	private static final String LOAD_FROM_DB = "SELECT o.charId, ch.char_name, ch.clanid, o.class_id, o.olympiad_points, o.competitions_won, o.competitions_lost " + "FROM olympiad_nobles o "
		+ "JOIN characters ch ON ch.charId = o.charId " + "WHERE ch.accesslevel = 0 AND o.competitions_done >= ?";

	public static final OlympiadRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final OlympiadRankingManager INSTANCE = new OlympiadRankingManager();
	}

	protected @Override void loadFromDb() {
		rankers.putAll(loadIntoMap());
	}

	protected @Override final Map<Integer, RankerTemplate> loadIntoMap() {
		final Map<Integer, RankerTemplate> out = new HashMap<>();
		try(final Connection con = DatabaseFactory.getConnection();
			final PreparedStatement ps = con.prepareStatement(LOAD_FROM_DB)) {
			ps.setInt(1, Config.OLYMPIAD_RANKING_MIN_MATCHES);
			try(final ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					final int charId = rs.getInt("charId");
					final String charName = rs.getString("char_name");
					final int clanId = rs.getInt("clanid");
					final int classId = rs.getInt("class_id");
					final int points = rs.getInt("olympiad_points");
					final int wins = rs.getInt("competitions_won");
					final int losses = rs.getInt("competitions_lost");
					// valueCount=points (sort key), secondaryValue=wins, extraName=losses
					out.put(charId, new RankerTemplate(charName, clanId, classId, points, wins, String.valueOf(losses)));
				}
			}
		} catch (final SQLException e) {
			LOGGER.warning("Error loading Olympiad ranking: " + e.getMessage());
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

	public final List<RankerTemplate> getRankersForPage(final int page, final int perPage, final int classFilter) {
		final List<RankerTemplate> sorted = rankers.values().stream().filter(r -> classFilter == 0 || r.getClassId() == classFilter).sorted((a, b) -> Integer.compare(b.getValueCount(), a.getValueCount())).toList();
		final int offset = (page - 1) * perPage;
		if (offset >= sorted.size())
			return Collections.emptyList();
		return sorted.subList(offset, Math.min(offset + perPage, sorted.size()));
	}

	public final int getTotalFilteredPages(final int perPage, final int classFilter) {
		final long count = classFilter == 0 ? rankers.size() : rankers.values().stream().filter(r -> r.getClassId() == classFilter).count();
		return (int) Math.ceil((double) count / perPage);
	}
}