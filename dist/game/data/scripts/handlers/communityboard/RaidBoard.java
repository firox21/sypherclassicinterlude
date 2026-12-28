package handlers.communityboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.instancemanager.DBSpawnManager;
import org.syphercore.gameserver.instancemanager.GrandBossManager;
import org.syphercore.gameserver.instancemanager.SpecialBossManager;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.network.serverpackets.ShowMiniMap;
import org.syphercore.gameserver.util.Broadcast;

/**
 * @date April 19, 2026
 */
public class RaidBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbsboss"
	};
	private static final String HTML_DIR = "data/html/CommunityBoard/Custom/boss/";

	private static final String QUICK_VAR_TAB = "@raid_tab";
	private static final String QUICK_VAR_PAGE = "@raid_page";
	private static final String QUICK_VAR_SORT_TYPE = "@raid_sort_type";
	private static final String QUICK_VAR_SORT_DIR = "@raid_sort_dir";

	private static final int PER_PAGE = 20;

	private static final int TAB_EPICS = 90;
	private static final int TAB_SUBCLASS_NOBLESSE = 91;
	private static final int TAB_SPECIAL = 92;
	private static final int[] TABS = {
		20, 30, 40, 50, 60, 70, 80, 90, TAB_SUBCLASS_NOBLESSE, TAB_SPECIAL
	};

	private static final String GREEN_FORE = "L2UI_Emerge.html.SimpleBtnGreen";
	private static final String GREEN_BACK = "L2UI_Emerge.html.SimpleBtnGreen_Down";
	private static final String BROWN_FORE = "L2UI_Emerge.html.SimpleBtnBrown";
	private static final String BROWN_BACK = "L2UI_Emerge.html.SimpleBtnBrown_Down";

	private static final String ROW_BG_A = "L2UI_Emerge.html.Bg4";
	private static final String ROW_BG_B = "L2UI_Emerge.html.Bg3";

	private enum SortType {
		LEVEL("Lvl.", "lvl"),
		NAME("Name", "name"),
		STATUS("Status", "status"),
		RESPAWN("Respawn", "respawn");

		final String label, phKey;

		SortType(final String label, final String phKey) {
			this.label = label;
			this.phKey = phKey;
		}

		final Comparator<NpcTemplate> comparator(final SortDirection dir) {
			final Comparator<NpcTemplate> base = switch (this) {
				case NAME -> Comparator.comparing(NpcTemplate::getName, String.CASE_INSENSITIVE_ORDER);
				case STATUS -> Comparator.comparingInt(npc -> getStatusRank(npc, npc.isType("GrandBoss")));
				case LEVEL -> Comparator.comparingInt(NpcTemplate::getLevel);
				case RESPAWN -> Comparator.comparingLong(npc -> getRespawnSortMillis(npc, npc.isType("GrandBoss")));
			};
			return dir == SortDirection.DESC ? base.reversed() : base;
		}
	}

	private enum SortDirection {
		ASC,
		DESC;

		SortDirection toggle() {
			return this == ASC ? DESC : ASC;
		}
	}

	private static final String sortDirIcon(final SortDirection dir) {
		return switch (dir) {
			case ASC -> "<img src=l2ui_ct1.clan_DF_warlist_arrow1 width=14 height=14>";
			case DESC -> "<img src=l2ui_ct1.clan_DF_warlist_arrow5 width=14 height=14>";
		};
	}

	public @Override final String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		if (!command.startsWith(COMMANDS[0]))
			return true;

		if (command.startsWith("_bbsboss_radar")) {
			handleRadar(command, player);
			return true;
		}

		final String trimmed = command.trim();
		int tab;
		int page;

		if (trimmed.startsWith("_bbsboss_sort")) {
			final String[] parts = trimmed.split(";");
			SortType type = SortType.LEVEL;
			SortDirection dir = SortDirection.ASC;
			if (parts.length >= 3) {
				try {
					type = SortType.valueOf(parts[1]);
				} catch (final IllegalArgumentException ignored) {
				}
				try {
					dir = SortDirection.valueOf(parts[2]);
				} catch (final IllegalArgumentException ignored) {
				}
			}
			player.getQuickVariables().set(QUICK_VAR_SORT_TYPE, type.ordinal());
			player.getQuickVariables().set(QUICK_VAR_SORT_DIR, dir.ordinal());
			final int storedTab = player.getQuickVariables().getInt(QUICK_VAR_TAB);
			tab = storedTab > 0 ? storedTab : defaultTab(player);
			page = Math.max(1, player.getQuickVariables().getInt(QUICK_VAR_PAGE));
		}
		else if (trimmed.startsWith("_bbsboss_tab")) {
			tab = parseTabId(trimmed.substring("_bbsboss_tab".length()));
			page = 1;
			player.getQuickVariables().set(QUICK_VAR_TAB, tab);
			player.getQuickVariables().set(QUICK_VAR_PAGE, 1);
		}
		else {
			final int storedTab = player.getQuickVariables().getInt(QUICK_VAR_TAB);
			tab = storedTab > 0 ? storedTab : defaultTab(player);

			final int pageIdx = trimmed.indexOf("page ");
			if (pageIdx >= 0) {
				try {
					page = Math.max(1, Integer.parseInt(trimmed.substring(pageIdx + 5).trim()));
				} catch (final NumberFormatException e) {
					page = Math.max(1, player.getQuickVariables().getInt(QUICK_VAR_PAGE));
				}
			}
			else {
				tab = defaultTab(player);
				page = 1;
			}
			player.getQuickVariables().set(QUICK_VAR_TAB, tab);
			player.getQuickVariables().set(QUICK_VAR_PAGE, page);
		}

		showRaidBoard(player, tab, page);
		return true;
	}

	private static final String radarButton(final int npcId) {
		return "<button action=\"bypass -h _bbsboss_radar;" + npcId + "\" value=\"Radar\" width=60 height=18 fore=\"L2UI_Emerge.html.SimpleBtnBrown\" back=\"L2UI_Emerge.html.SimpleBtnBrown_Down\">";
	}

	private static final int defaultTab(final Player player) {
		final int level = player.getLevel();
		return level >= 80 ? 80 : (level / 10) * 10;
	}

	private static final int parseTabId(final String s) {
		try {
			final int v = Integer.parseInt(s.trim());
			for (final int t : TABS) {
				if (t == v)
					return t;
			}
		} catch (final NumberFormatException ignored) {
		}
		return 20;
	}

	private void showRaidBoard(final Player player, final int tab, final int page) {
		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "raid_status.html");
		String header = HtmCache.getInstance().getHtm(player, HTML_DIR + "header.html");
		header = populateHeader(header, tab);
		html = html.replace("%header%", header);

		final SortType sortType = fromOrdinal(SortType.values(), player.getQuickVariables().getInt(QUICK_VAR_SORT_TYPE), SortType.LEVEL);
		final SortDirection sortDir = fromOrdinal(SortDirection.values(), player.getQuickVariables().getInt(QUICK_VAR_SORT_DIR), SortDirection.ASC);
		html = populateSortHeaders(html, sortType, sortDir);

		final List<NpcTemplate> raids = getFilteredRaids(tab);
		raids.sort(sortType.comparator(sortDir));
		final int total = raids.size();
		final int totalPages = Math.max(1, (total + PER_PAGE - 1) / PER_PAGE);
		final int safePage = Math.min(Math.max(1, page), totalPages);
		player.getQuickVariables().set(QUICK_VAR_PAGE, safePage);

		final int start = (safePage - 1) * PER_PAGE;
		final int end = Math.min(start + PER_PAGE, total);
		final String template = HtmCache.getInstance().getHtm(player, HTML_DIR + "raid_status_template.html");
		final StringBuilder sbTable = new StringBuilder();

		for (int r = 0; r < PER_PAGE; r++) {
			final int dataIdx = start + r;
			final String rowBg = (r % 2 == 0) ? ROW_BG_A : ROW_BG_B;
			if (dataIdx < end)
				sbTable.append(buildRow(template, raids.get(dataIdx), rowBg));
			else
				sbTable.append(buildEmptyRow(template, rowBg));
		}

		html = html.replace("%table%", sbTable.toString()).replace("%pagination%", buildPagination(safePage, totalPages));
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private static final <T> T fromOrdinal(final T[] values, final int ord, final T fallback) {
		return ord >= 0 && ord < values.length ? values[ord] : fallback;
	}

	private static final List<NpcTemplate> getFilteredRaids(final int tab) {
		final List<NpcTemplate> result;
		if (tab == TAB_EPICS) {
			result = new ArrayList<>(NpcData.getInstance().getAllGrands());
			result.removeIf(npc -> Broadcast.isSubclassNoblessRaid(npc.getId()) || npc.getId() == 29047 || npc.getId() == 29019 || npc.getId() == 29066 || npc.getId() == 29067 || GrandBossManager.getInstance().getStatus(npc.getId()) == -1);
			return result;
		}
		if (tab == TAB_SUBCLASS_NOBLESSE) {
			final int[] subclassNoblessIds = Broadcast.getSubclassNoblessRaidIds();
			result = new ArrayList<>(subclassNoblessIds.length);
			for (final int id : subclassNoblessIds) {
				final NpcTemplate tpl = NpcData.getInstance().getTemplate(id);
				if (tpl != null)
					result.add(tpl);
			}
			return result;
		}
		if (tab == TAB_SPECIAL) {
			final int[] specialIds = SpecialBossManager.getInstance().getBossIds();
			result = new ArrayList<>(specialIds.length);
			for (final int id : specialIds) {
				final NpcTemplate tpl = NpcData.getInstance().getTemplate(id);
				if (tpl != null)
					result.add(tpl);
			}
			return result;
		}
		final int[] levels = new int[10];
		for (int i = 0; i < 10; i++)
			levels[i] = tab + i;
		result = new ArrayList<>(NpcData.getInstance().getAllRaidsOfLevel(levels));
		result.removeIf(RaidBoard::isExcludedFromRaidBoard);
		return result;
	}

	private static final boolean isExcludedFromRaidBoard(final NpcTemplate npc) {
		if (SpecialBossManager.getInstance().isSpecialBoss(npc.getId()) || Broadcast.isSubclassNoblessRaid(npc.getId())) {
			return true;
		}
		if (npc.isType("GrandBoss")) {
			if (npc.getId() == 29047)
				return true;
			return GrandBossManager.getInstance().getStatus(npc.getId()) == -1;
		}
		return DBSpawnManager.getInstance().getStatus(npc.getId()).ordinal() == 2 || GrandBossManager.getInstance().getStatus(npc.getId()) != -1;
	}

	private static final String buildRow(final String template, final NpcTemplate npc, final String rowBg) {
		final int npcId = npc.getId();
		final String nameColor, statusColor, statusText, respawnText;

		if (npc.isType("GrandBoss")) {
			final int gs = GrandBossManager.getInstance().getStatus(npcId);
			final boolean dead = switch (npcId) {
				case 29020 -> gs >= 3; // Baium: alive through states 0-2
				case 29046 -> gs >= 2; // Frintezza: alive through states 0-1
				default -> gs >= 1;
			};
			if (dead) {
				final long rt = GrandBossManager.getInstance().getStatSet(npcId).getLong("respawn_time") - System.currentTimeMillis();
				nameColor = "a7a7a7";
				statusColor = "a7a7a7";
				statusText = "Dead";
				respawnText = formatRespawn(rt);
			}
			else {
				nameColor = "fbb655";
				statusColor = "90EE90";
				statusText = "Alive";
				respawnText = "-";
			}
		}
		else {
			int status = DBSpawnManager.getInstance().getStatus(npcId).ordinal();
			if (status == 0) {
				final Npc inst = DBSpawnManager.getInstance().getNpcs().get(npcId);
				if (inst != null && !inst.isDead() && inst instanceof Attackable && ((Attackable) inst).getAggroList().size() > 0)
					status = 13;
			}
			switch (status) {
				case 13 -> {
					nameColor = "e9627d";
					statusColor = "e9627d";
					statusText = "In Combat";
					respawnText = "-";
				}
				case 0 -> {
					nameColor = "fbb655";
					statusColor = "90EE90";
					statusText = "Alive";
					respawnText = "-";
				}
				default -> {
					nameColor = "a7a7a7";
					statusColor = "a7a7a7";
					statusText = "Dead";
					respawnText = queryRespawnTime(npcId);
				}
			}
		}
		return template.replace("%row_bg%", rowBg).replace("%level%", String.valueOf(npc.getLevel())).replace("%name_color%", nameColor).replace("%name%", npc.getName()).replace("%status_color%", statusColor).replace("%status%", statusText).replace("%respawn%", respawnText).replace("%radar%", radarButton(npcId));
	}

	private static final String buildEmptyRow(final String template, final String rowBg) {
		final String neutral = "a7a7a7";
		return template.replace("%row_bg%", rowBg).replace("%level%", "\u00A0").replace("%name_color%", neutral).replace("%name%", "\u00A0").replace("%status_color%", neutral).replace("%status%", "\u00A0").replace("%respawn%", "\u00A0").replace("%radar%", "");
	}

	private static final int getStatusRank(final NpcTemplate npc, final boolean isGrand) {
		if (isGrand) {
			final int gs = GrandBossManager.getInstance().getStatus(npc.getId());
			final boolean dead = switch (npc.getId()) {
				case 29020 -> gs >= 3; // Baium
				case 29046 -> gs >= 2; // Frintezza
				default -> gs >= 1;
			};
			return dead ? 2 : 0;
		}
		int status = DBSpawnManager.getInstance().getStatus(npc.getId()).ordinal();
		if (status == 0) {
			final Npc inst = DBSpawnManager.getInstance().getNpcs().get(npc.getId());
			if (inst != null && !inst.isDead() && inst instanceof Attackable && ((Attackable) inst).getAggroList().size() > 0)
				return 1;
		}
		return status == 0 ? 0 : 2;
	}

	private static final long queryRaidRespawnRemainingMillis(final int npcId) {
		try(final Connection con = DatabaseFactory.getConnection(); final PreparedStatement stmt = con.prepareStatement("SELECT respawnTime FROM npc_respawns WHERE id=?")) {
			stmt.setInt(1, npcId);
			try(final ResultSet rs = stmt.executeQuery()) {
				if (rs.next())
					return Math.max(0L, rs.getLong("respawnTime") - System.currentTimeMillis());
			}
		} catch (final Exception ignored) {
		}
		return Long.MAX_VALUE;
	}

	private static final String queryRespawnTime(final int npcId) {
		final long rt = queryRaidRespawnRemainingMillis(npcId);
		return rt == Long.MAX_VALUE ? "-" : formatRespawn(rt);
	}

	private static final long getRespawnSortMillis(final NpcTemplate npc, final boolean isGrand) {
		final int npcId = npc.getId();
		if (isGrand) {
			final int gs = GrandBossManager.getInstance().getStatus(npcId);
			final boolean dead = switch (npcId) {
				case 29020 -> gs >= 3; // Baium
				case 29046 -> gs >= 2; // Frintezza
				default -> gs >= 1;
			};
			if (!dead)
				return 0L;
			final StatSet stat = GrandBossManager.getInstance().getStatSet(npcId);
			if (stat == null)
				return Long.MAX_VALUE;
			return Math.max(0L, stat.getLong("respawn_time") - System.currentTimeMillis());
		}
		int status = DBSpawnManager.getInstance().getStatus(npcId).ordinal();
		if (status == 0) {
			final Npc inst = DBSpawnManager.getInstance().getNpcs().get(npcId);
			if (inst != null && !inst.isDead() && inst instanceof Attackable && ((Attackable) inst).getAggroList().size() > 0)
				return 0L;
			return 0L;
		}
		if (status == 13)
			return 0L;
		return queryRaidRespawnRemainingMillis(npcId);
	}

	private static final String formatRespawn(final long millis) {
		if ((millis <= 0) || (millis == Long.MAX_VALUE))
			return "-";
		final long days = TimeUnit.MILLISECONDS.toDays(millis);
		final long hours = TimeUnit.MILLISECONDS.toHours(millis) % 24;
		final long mins = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
		if (days > 0)
			return days + "d " + hours + "h " + mins + "m";
		if (hours > 0)
			return hours + "h " + mins + "m";
		return mins + "m";
	}

	private static final String populateHeader(String header, final int activeTab) {
		for (final int t : TABS) {
			final boolean active = t == activeTab;
			header = header.replace("%tab" + t + "_action%", active ? " " : "bypass -h _bbsboss_tab" + t).replace("%tab" + t + "_fore%", active ? GREEN_FORE : BROWN_FORE).replace("%tab" + t
				+ "_back%", active ? GREEN_BACK : BROWN_BACK);
		}
		return header;
	}

	private static final String populateSortHeaders(String html, final SortType activeType, final SortDirection activeDir) {
		for (final SortType type : SortType.values()) {
			final boolean active = type == activeType;
			final SortDirection nextDir = active ? activeDir.toggle() : SortDirection.ASC;
			final String action = "bypass -h _bbsboss_sort;" + type.name() + ";" + nextDir.name();
			final String icon = active ? sortDirIcon(activeDir) : "";
			html = html.replace("%sort_" + type.phKey + "_action%", action).replace("%sort_" + type.phKey + "_label%", type.label).replace("%sort_" + type.phKey + "_icon%", icon);
		}
		return html;
	}

	private static void handleRadar(final String command, final Player player) {
		final int semi = command.indexOf(';');
		if (semi < 0)
			return;
		try {
			final int npcId = Integer.parseInt(command.substring(semi + 1).trim());
			final Npc inst = DBSpawnManager.getInstance().getNpcs().get(npcId);
			if (inst != null && !inst.isDead()) {
				player.sendPacket(new ShowMiniMap(1665));
				player.getRadar().addMarker(inst.getX(), inst.getY(), inst.getZ());
				return;
			}
			player.sendMessage("This boss is not currently active.");
		} catch (final NumberFormatException ignored) {
		}
	}

	private static final String buildPagination(final int page, final int totalPages) {
		if (totalPages <= 1)
			return "";
		final String btnCurrent = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_current.html");
		final String btnPage = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_page.html");
		final String btnPrev = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_prev.html");
		final String btnNext = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_next.html");
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=776 cellpadding=0 cellspacing=0>");
		sb.append("<tr><td align=center><table width=").append(Math.min(totalPages, 10) * 28).append(">");
		sb.append("<tr>");
		if (page > 1)
			sb.append(btnPrev.replace("%page%", String.valueOf(page - 1)));
		final int startPage = Math.max(1, page - 4);
		final int endPage = Math.min(totalPages, startPage + 9);
		for (int i = startPage; i <= endPage; i++) {
			if (i == page)
				sb.append(btnCurrent.replace("%page%", String.valueOf(i)));
			else
				sb.append(btnPage.replace("%page%", String.valueOf(i)));
		}
		if (page < totalPages)
			sb.append(btnNext.replace("%page%", String.valueOf(page + 1)));
		sb.append("</tr></table></td></tr></table>");
		return sb.toString();
	}
}