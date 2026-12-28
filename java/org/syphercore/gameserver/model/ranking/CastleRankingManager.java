package org.syphercore.gameserver.model.ranking;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.instancemanager.CastleManager;
import org.syphercore.gameserver.model.SiegeClan;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.siege.Castle;
import org.syphercore.gameserver.model.siege.Siege;

/**
 * @date April 18, 2026
 */
public class CastleRankingManager {
	private static final Logger LOGGER = Logger.getLogger(CastleRankingManager.class.getName());

	public record CastleEntry(String castleName, String ownerClanName, String ownerLeaderName, String siegeDateStr, List<String> attackerNames, List<String> defenderNames) {
	}

	public static final CastleRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final CastleRankingManager INSTANCE = new CastleRankingManager();
	}

	public final List<CastleEntry> getCastleEntries() {
		final Collection<Castle> castles = CastleManager.getInstance().getCastles();
		final List<CastleEntry> entries = new ArrayList<>(castles.size());
		for (final Castle castle : castles) {
			entries.add(buildEntry(castle));
		}
		LOGGER.fine("Built " + entries.size() + " castle ranking entries.");
		return entries;
	}

	private final CastleEntry buildEntry(final Castle castle) {
		final Clan owner = castle.getOwner();
		final String ownerClanName = owner != null ? owner.getName() : "-";
		final String ownerLeaderName = owner != null ? owner.getLeaderName() : "-";

		final Calendar siegeDate = castle.getSiegeDate();
		final String dateStr = siegeDate != null ? new SimpleDateFormat("MM/dd/yyyy HH:mm").format(siegeDate.getTime()) : "-";

		final Siege siege = castle.getSiege();
		final List<String> attackerNames = buildClanNames(siege.getAttackerClans());
		final List<String> defenderNames = buildClanNames(siege.getDefenderClans());

		return new CastleEntry(castle.getName(), ownerClanName, ownerLeaderName, dateStr, attackerNames, defenderNames);
	}

	private final List<String> buildClanNames(final Collection<SiegeClan> siegeClans) {
		final List<String> names = new ArrayList<>();
		final ClanTable clanTable = ClanTable.getInstance();
		for (final SiegeClan sc : siegeClans) {
			final Clan clan = clanTable.getClan(sc.getClanId());
			if (clan == null)
				continue;
			names.add(clan.getName());
		}
		return names;
	}
}