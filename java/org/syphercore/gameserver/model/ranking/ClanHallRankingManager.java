package org.syphercore.gameserver.model.ranking;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.instancemanager.FortManager;
import org.syphercore.gameserver.model.SiegeClan;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.siege.Fort;
import org.syphercore.gameserver.model.siege.FortSiege;

/**
 * @date April 18, 2026
 */
public class ClanHallRankingManager {
	private static final Logger LOGGER = Logger.getLogger(ClanHallRankingManager.class.getName());

	public record HallEntry(String hallName, String ownerClanName, String ownerLeaderName, String siegeDateStr, List<String> attackerNames, String defenderName) {
	}

	public static ClanHallRankingManager getInstance() {
		return SingletonHolder.INSTANCE;
	}

	private static class SingletonHolder {
		private static final ClanHallRankingManager INSTANCE = new ClanHallRankingManager();
	}

	public final List<HallEntry> getHallEntries() {
		final Collection<Fort> forts = FortManager.getInstance().getForts();
		final List<HallEntry> entries = new ArrayList<>(forts.size());
		for (final Fort fort : forts) {
			entries.add(buildEntry(fort));
		}
		LOGGER.fine("Built " + entries.size() + " hall ranking entries.");
		return entries;
	}

	private final HallEntry buildEntry(final Fort fort) {
		final Clan owner = fort.getOwnerClan();
		final String ownerClanName = owner != null ? owner.getName() : "-";
		final String ownerLeaderName = owner != null ? owner.getLeaderName() : "-";

		final Calendar siegeDate = fort.getSiegeDate();
		final String dateStr = siegeDate != null ? new SimpleDateFormat("MM/dd/yyyy HH:mm").format(siegeDate.getTime()) : "-";

		final FortSiege siege = fort.getSiege();
		final List<String> attackerNames = buildAttackerNames(siege.getAttackerClans());

		return new HallEntry(fort.getName(), ownerClanName, ownerLeaderName, dateStr, attackerNames, ownerClanName);
	}

	private final List<String> buildAttackerNames(final Collection<SiegeClan> siegeClans) {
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