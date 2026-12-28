package handlers.communityboard;

import java.util.List;
import java.util.StringTokenizer;

import org.syphercore.Config;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.xml.ClassListData;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.ClassInfoHolder;
import org.syphercore.gameserver.model.ranking.AbstractRankingManager;
import org.syphercore.gameserver.model.ranking.CastleRankingManager;
import org.syphercore.gameserver.model.ranking.ClanHallRankingManager;
import org.syphercore.gameserver.model.ranking.ClanPvPRankingManager;
import org.syphercore.gameserver.model.ranking.ClanRankingManager;
import org.syphercore.gameserver.model.ranking.LevelRankingManager;
import org.syphercore.gameserver.model.ranking.OlympiadRankingManager;
import org.syphercore.gameserver.model.ranking.PKRankingManager;
import org.syphercore.gameserver.model.ranking.PvPRankingManager;
import org.syphercore.gameserver.model.ranking.RankerTemplate;

/**
 * @date April 15, 2026
 */
public class RankingBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbsrank",
	};

	private static final String HTML_DIR = "data/html/CommunityBoard/Custom/ranking/";

	private static final String QUICK_VAR_RANK = "@ranking_page";
	private static final String QUICK_VAR_RANK_LIST_PAGE = "@ranking_list_page";
	private static final String QUICK_VAR_RANK_CLASS = "@ranking_olympiad_class";

	private static final String GREEN_FORE = "L2UI_Emerge.html.SimpleBtnGreen";
	private static final String GREEN_BACK = "L2UI_Emerge.html.SimpleBtnGreen_Down";
	private static final String BROWN_FORE = "L2UI_Emerge.html.SimpleBtnBrown";
	private static final String BROWN_BACK = "L2UI_Emerge.html.SimpleBtnBrown_Down";

	private static final String CLASS_GREEN_FORE = "L2UI_Emerge.html.SimpleBtnGreen";
	private static final String CLASS_GREEN_BACK = "L2UI_Emerge.html.SimpleBtnGreen_Down";
	private static final String CLASS_BROWN_FORE = "L2UI_Emerge.html.SimpleBtnBrown";
	private static final String CLASS_BROWN_BACK = "L2UI_Emerge.html.SimpleBtnBrown_Down";

	private static final int[] OLYMPIAD_CLASS_IDS = {
		88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118
	};

	private static final String RANK_ROW_BG_A = "L2UI_Emerge.Bg4";
	private static final String RANK_ROW_BG_B = "L2UI_Emerge.Bg3";

	// The Rankings tab: the best players in PvP and in PK on one page.
	private static final int TOP_COUNT = 15;
	private static final String TOP_ROW_BG_A = "1B1916";
	private static final String TOP_ROW_BG_B = "2B2620";

	private enum RankType {
		PVP("pvp", "rank_pvp.html", "rank_pvp_template.html", "%pvpCount%"),
		PK("pk", "rank_pk.html", "rank_pk_template.html", "%pkCount%"),
		LEVEL("level", "rank_level.html", "rank_level_template.html", "%level%"),
		CLANS("clans", "rank_clan.html", "rank_clan_template.html", "%clanLevel%"),
		CLAN_PVP("clanspvp", "rank_clan_pvp.html", "rank_clan_pvp_template.html", "%pvpCount%"),
		OLYMPIAD("olympiad", "rank_olympiad.html", "rank_olympiad_template.html", "%points%");

		final String id, htmlFile, templateFile, valuePlaceholder;

		RankType(final String id, final String htmlFile, final String templateFile, final String valuePlaceholder) {
			this.id = id;
			this.htmlFile = htmlFile;
			this.templateFile = templateFile;
			this.valuePlaceholder = valuePlaceholder;
		}

		final AbstractRankingManager manager() {
			return switch (this) {
				case PVP -> PvPRankingManager.getInstance();
				case PK -> PKRankingManager.getInstance();
				case LEVEL -> LevelRankingManager.getInstance();
				case CLANS -> ClanRankingManager.getInstance();
				case CLAN_PVP -> ClanPvPRankingManager.getInstance();
				case OLYMPIAD -> OlympiadRankingManager.getInstance();
			};
		}

		final int perPage() {
			return switch (this) {
				case PVP -> Config.PVP_RANKING_PER_PAGE;
				case PK -> Config.PK_RANKING_PER_PAGE;
				case LEVEL -> Config.LEVEL_RANKING_PER_PAGE;
				case CLANS -> Config.CLAN_RANKING_PER_PAGE;
				case CLAN_PVP -> Config.CLAN_PVP_RANKING_PER_PAGE;
				case OLYMPIAD -> Config.OLYMPIAD_RANKING_PER_PAGE;
			};
		}

		static final RankType fromId(final String id) {
			return switch (id) {
				case "pk" -> PK;
				case "level" -> LEVEL;
				case "clans" -> CLANS;
				case "clanspvp" -> CLAN_PVP;
				case "olympiad" -> OLYMPIAD;
				default -> PVP;
			};
		}
	}

	public @Override final String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	private final String populateHeader(final Player player, String header) {
		final String stored = player.getQuickVariables().getString(QUICK_VAR_RANK);
		final String currentPage = stored != null ? stored : "pvp";
		header = applyRankingTab(header, currentPage, "pvp", "bypass -h _bbsrank_pvp", "%pvp_action%", "%pvp_fore%", "%pvp_back%");
		header = applyRankingTab(header, currentPage, "pk", "bypass -h _bbsrank_pk", "%pk_action%", "%pk_fore%", "%pk_back%");
		header = applyRankingTab(header, currentPage, "level", "bypass -h _bbsrank_level", "%level_action%", "%level_fore%", "%level_back%");
		header = applyRankingTab(header, currentPage, "clans", "bypass -h _bbsrank_clans", "%clans_action%", "%clans_fore%", "%clans_back%");
		header = applyRankingTab(header, currentPage, "clanspvp", "bypass -h _bbsrank_clanspvp", "%clanspvp_action%", "%clanspvp_fore%", "%clanspvp_back%");
		header = applyRankingTab(header, currentPage, "olympiad", "bypass -h _bbsrank_olympiad", "%olympiad_action%", "%olympiad_fore%", "%olympiad_back%");
		header = applyRankingTab(header, currentPage, "castles", "bypass -h _bbsrank_castles", "%castles_action%", "%castles_fore%", "%castles_back%");
		header = applyRankingTab(header, currentPage, "halls", "bypass -h _bbsrank_halls", "%halls_action%", "%halls_fore%", "%halls_back%");
		// Titles tab hidden until title ranking is implemented.
		// header = applyRankingTab(header, currentPage, "titles", "bypass -h _bbsrank_titles", "%titles_action%", "%titles_fore%", "%titles_back%");
		return header;
	}

	private static final String applyRankingTab(final String header, final String currentPage, final String tabId, final String bypass, final String phAction, final String phFore, final String phBack) {
		final boolean active = tabId.equals(currentPage);
		return header.replace(phAction, active ? " " : bypass).replace(phFore, active ? GREEN_FORE : BROWN_FORE).replace(phBack, active ? GREEN_BACK : BROWN_BACK);
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		if (!command.startsWith(COMMANDS[0]))
			return true;
		if (command.trim().equals(COMMANDS[0])) {
			showTopPlayers(player);
			return true;
		}
		if (command.startsWith("_bbsrank_olympiad_class")) {
			if (!Config.ENABLE_OLYMPIAD_RANKING) {
				player.sendMessage("Olympiad ranking is currently disabled.");
				return false;
			}
			final int sc = command.indexOf(';');
			int classId = 0;
			if (sc > 0) {
				try {
					classId = Integer.parseInt(command.substring(sc + 1).trim());
				} catch (final NumberFormatException ignored) {
				}
			}
			player.getQuickVariables().set(QUICK_VAR_RANK, "olympiad");
			player.getQuickVariables().set(QUICK_VAR_RANK_CLASS, classId);
			player.getQuickVariables().set(QUICK_VAR_RANK_LIST_PAGE, 1);
			showOlympiadRanking(player, 1, classId);
			return true;
		}
		final String trimmed = command.trim();
		int page = 1;
		String rankingType;
		final int semi = trimmed.indexOf(';');
		if (semi > 0) {
			rankingType = tabCommandToType(trimmed.substring(0, semi));
			player.getQuickVariables().set(QUICK_VAR_RANK, rankingType);
			try {
				page = Math.max(1, Integer.parseInt(trimmed.substring(semi + 1).trim()));
			} catch (final NumberFormatException e) {
				page = 1;
			}
			player.getQuickVariables().set(QUICK_VAR_RANK_LIST_PAGE, page);
		}
		else {
			final StringTokenizer st = new StringTokenizer(trimmed);
			final String first = st.nextToken();
			if (st.hasMoreTokens() && "page".equalsIgnoreCase(st.nextToken())) {
				if (!st.hasMoreTokens()) {
					page = Math.max(1, player.getQuickVariables().getInt(QUICK_VAR_RANK_LIST_PAGE));
				}
				else {
					try {
						page = Math.max(1, Integer.parseInt(st.nextToken()));
					} catch (final NumberFormatException e) {
						page = Math.max(1, player.getQuickVariables().getInt(QUICK_VAR_RANK_LIST_PAGE));
					}
				}
				player.getQuickVariables().set(QUICK_VAR_RANK_LIST_PAGE, page);
				final String stored = player.getQuickVariables().getString(QUICK_VAR_RANK);
				rankingType = stored != null ? stored : "pvp";
			}
			else {
				rankingType = tabCommandToType(first);
				player.getQuickVariables().set(QUICK_VAR_RANK, rankingType);
				page = 1;
				player.getQuickVariables().set(QUICK_VAR_RANK_LIST_PAGE, page);
				if ("olympiad".equals(rankingType))
					player.getQuickVariables().set(QUICK_VAR_RANK_CLASS, 0);
			}
		}
		if ("halls".equals(rankingType)) {
			if (!Config.ENABLE_HALL_RANKING) {
				player.sendMessage("Hall ranking is currently disabled.");
				return false;
			}
			showHallRanking(player);
			return true;
		}
		if ("castles".equals(rankingType)) {
			if (!Config.ENABLE_CASTLE_RANKING) {
				player.sendMessage("Castle ranking is currently disabled.");
				return false;
			}
			showCastleRanking(player);
			return true;
		}
		final RankType type = RankType.fromId(rankingType);
		switch (type) {
			case PVP -> {
				if (!Config.ENABLE_PVP_RANKING) {
					player.sendMessage("PvP ranking is currently disabled.");
					return false;
				}
			}
			case PK -> {
				if (!Config.ENABLE_PK_RANKING) {
					player.sendMessage("PK ranking is currently disabled.");
					return false;
				}
			}
			case LEVEL -> {
				if (!Config.ENABLE_LEVEL_RANKING) {
					player.sendMessage("Level ranking is currently disabled.");
					return false;
				}
			}
			case CLANS -> {
				if (!Config.ENABLE_CLAN_RANKING) {
					player.sendMessage("Clan ranking is currently disabled.");
					return false;
				}
			}
			case CLAN_PVP -> {
				if (!Config.ENABLE_CLAN_PVP_RANKING) {
					player.sendMessage("Clan PvP ranking is currently disabled.");
					return false;
				}
			}
			case OLYMPIAD -> {
				if (!Config.ENABLE_OLYMPIAD_RANKING) {
					player.sendMessage("Olympiad ranking is currently disabled.");
					return false;
				}
			}
		}
		showRanking(player, page, type);
		return true;
	}

	private static final String tabCommandToType(final String tabCmd) {
		return switch (tabCmd) {
			case "_bbsrank_pk" -> "pk";
			case "_bbsrank_level" -> "level";
			case "_bbsrank_clanspvp" -> "clanspvp";
			case "_bbsrank_clans" -> "clans";
			case "_bbsrank_olympiad" -> "olympiad";
			case "_bbsrank_castles" -> "castles";
			case "_bbsrank_halls" -> "halls";
			case "_bbsrank_titles" -> "titles";
			default -> "pvp";
		};
	}

	private static final void showTopPlayers(final Player player) {
		final String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "top_players.html");
		final String row = HtmCache.getInstance().getHtm(player, HTML_DIR + "top_players_row.html");
		final List<RankerTemplate> pvp = Config.ENABLE_PVP_RANKING ? PvPRankingManager.getInstance().getTopRankers(TOP_COUNT) : List.of();
		final List<RankerTemplate> pk = Config.ENABLE_PK_RANKING ? PKRankingManager.getInstance().getTopRankers(TOP_COUNT) : List.of();
		CommunityBoardHandler.separateAndSend(html.replace("%pvp_rows%", buildTopRows(row, pvp)).replace("%pk_rows%", buildTopRows(row, pk)), player);
	}

	/** Always {@link #TOP_COUNT} rows. Players without a single kill are not listed. */
	private static final String buildTopRows(final String template, final List<RankerTemplate> rankers) {
		final StringBuilder rows = new StringBuilder();
		for (int i = 0; i < TOP_COUNT; i++) {
			final RankerTemplate ranker = (i < rankers.size()) && (rankers.get(i).getValueCount() > 0) ? rankers.get(i) : null;
			final String color = switch (i) {
				case 0 -> "FFD700";
				case 1 -> "C0C0C0";
				case 2 -> "CD7F32";
				default -> "B09979";
			};
			rows.append(template.replace("%row_bg%", i % 2 == 0 ? TOP_ROW_BG_A : TOP_ROW_BG_B).replace("%color%", color).replace("%rank%", String.valueOf(i + 1)).replace("%count%", ranker == null ? "-"
				: String.valueOf(ranker.getValueCount())).replace("%clan%", ranker == null ? "-" : ranker.getClanName()).replace("%name%", ranker == null ? "-" : ranker.getName()));
		}
		return rows.toString();
	}

	private void showRanking(final Player player, final int page, final RankType type) {
		if (type == RankType.OLYMPIAD) {
			final int classFilter = player.getQuickVariables().getInt(QUICK_VAR_RANK_CLASS);
			showOlympiadRanking(player, page, classFilter);
			return;
		}
		player.getQuickVariables().set(QUICK_VAR_RANK, type.id);
		player.getQuickVariables().set(QUICK_VAR_RANK_LIST_PAGE, page);

		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + type.htmlFile);
		String header = HtmCache.getInstance().getHtm(player, HTML_DIR + "header.html");
		header = populateHeader(player, header);
		html = html.replace("%header%", header);

		final AbstractRankingManager manager = type.manager();
		final int perPage = type.perPage();
		final List<RankerTemplate> infos = manager.getRankersForPage(page, perPage);
		final int totalPages = manager.getTotalPages(perPage);
		final String template = HtmCache.getInstance().getHtm(player, HTML_DIR + type.templateFile);
		final int startRank = (page - 1) * perPage;
		final StringBuilder sbTable = new StringBuilder();

		for (int i = 0; i < perPage; i++) {
			final RankerTemplate temp = infos.size() > i ? infos.get(i) : null;
			final int actualRank = startRank + i + 1;
			final String rowBg = (actualRank % 2 == 1) ? RANK_ROW_BG_A : RANK_ROW_BG_B;
			sbTable.append(template.replace("%row_bg%", rowBg).replace("%rank%", getRankIcon(actualRank)).replace("%name%", temp == null ? "-" : temp.getName()).replace(type.valuePlaceholder, temp == null ? "-"
				: String.valueOf(temp.getValueCount())).replace("%clanLevel%", temp == null ? "-" : String.valueOf(type == RankType.CLAN_PVP ? temp.getSecondaryValue() : temp.getValueCount())).replace("%reputation%", temp == null ? "-"
					: String.valueOf(temp.getSecondaryValue())).replace("%leaderName%", temp == null ? "-"
						: temp.getExtraName()).replace("%clan%", temp == null ? "-" : temp.getClanName()).replace("%className%", temp == null ? "-" : temp.getClassName()));
		}

		html = html.replace("%table%", sbTable.toString()).replace("%pagination%", buildPagination(page, totalPages));
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showOlympiadRanking(final Player player, final int page, final int classFilter) {
		player.getQuickVariables().set(QUICK_VAR_RANK, "olympiad");
		player.getQuickVariables().set(QUICK_VAR_RANK_LIST_PAGE, page);

		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "rank_olympiad.html");
		String header = HtmCache.getInstance().getHtm(player, HTML_DIR + "header.html");
		header = populateHeader(player, header);
		html = html.replace("%header%", header);

		final OlympiadRankingManager manager = OlympiadRankingManager.getInstance();
		final int perPage = Config.OLYMPIAD_RANKING_PER_PAGE;
		final List<RankerTemplate> infos = manager.getRankersForPage(page, perPage, classFilter);
		final int totalPages = manager.getTotalFilteredPages(perPage, classFilter);
		final String template = HtmCache.getInstance().getHtm(player, HTML_DIR + "rank_olympiad_template.html");
		final int startRank = (page - 1) * perPage;
		final StringBuilder sbTable = new StringBuilder();

		for (int i = 0; i < perPage; i++) {
			final RankerTemplate temp = infos.size() > i ? infos.get(i) : null;
			final int actualRank = startRank + i + 1;
			final String rowBg = (actualRank % 2 == 1) ? RANK_ROW_BG_A : RANK_ROW_BG_B;
			sbTable.append(template.replace("%row_bg%", rowBg).replace("%rank%", getRankIcon(actualRank)).replace("%name%", temp == null ? "-" : temp.getName()).replace("%wins%", temp == null ? "-"
				: String.valueOf(temp.getSecondaryValue())).replace("%loss%", temp == null ? "-" : temp.getExtraName()).replace("%points%", temp == null ? "-" : String.valueOf(temp.getValueCount())));
		}

		html = html.replace("%classList%", buildOlympiadClassList(classFilter)).replace("%table%", sbTable.toString()).replace("%pagination%", buildPagination(page, totalPages));
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showHallRanking(final Player player) {
		player.getQuickVariables().set(QUICK_VAR_RANK, "halls");

		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "rank_hall.html");
		String header = HtmCache.getInstance().getHtm(player, HTML_DIR + "header.html");
		header = populateHeader(player, header);
		html = html.replace("%header%", header);

		final List<ClanHallRankingManager.HallEntry> entries = ClanHallRankingManager.getInstance().getHallEntries();
		final String template = HtmCache.getInstance().getHtm(player, HTML_DIR + "rank_hall_template.html");
		final StringBuilder sbTable = new StringBuilder();

		for (int i = 0; i < entries.size(); i++) {
			final ClanHallRankingManager.HallEntry entry = entries.get(i);
			final int rank = i + 1;
			final String rowBg = (rank % 2 == 1) ? RANK_ROW_BG_A : RANK_ROW_BG_B;
			sbTable.append(template.replace("%row_bg%", rowBg).replace("%index%", String.valueOf(rank)).replace("%hallName%", entry.hallName()).replace("%ownerClan%", entry.ownerClanName()).replace("%ownerLeader%",
				entry.ownerLeaderName()).replace("%nextSiegeDate%", entry.siegeDateStr()).replace("%defendingClan%", "\"" + entry.defenderName() + "\"").replace("%attackingClans%", buildCastleTooltip(entry.attackerNames())));
		}

		html = html.replace("%table%", sbTable.toString()).replace("%pagination%", "");
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showCastleRanking(final Player player) {
		player.getQuickVariables().set(QUICK_VAR_RANK, "castles");

		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "rank_castle.html");
		String header = HtmCache.getInstance().getHtm(player, HTML_DIR + "header.html");
		header = populateHeader(player, header);
		html = html.replace("%header%", header);

		final List<CastleRankingManager.CastleEntry> entries = CastleRankingManager.getInstance().getCastleEntries();
		final String template = HtmCache.getInstance().getHtm(player, HTML_DIR + "rank_castle_template.html");
		final StringBuilder sbTable = new StringBuilder();

		for (int i = 0; i < entries.size(); i++) {
			final CastleRankingManager.CastleEntry entry = entries.get(i);
			final int rank = i + 1;
			final String rowBg = (rank % 2 == 1) ? RANK_ROW_BG_A : RANK_ROW_BG_B;
			sbTable.append(template.replace("%row_bg%", rowBg).replace("%index%", String.valueOf(rank)).replace("%castleName%", entry.castleName()).replace("%ownerClan%", entry.ownerClanName()).replace("%ownerLeader%", entry.ownerLeaderName()).replace("%nextSiegeDate%", entry.siegeDateStr()).replace("%defendingClans%", buildCastleTooltip(entry.defenderNames())).replace("%attackingClans%", buildCastleTooltip(entry.attackerNames())));
		}

		html = html.replace("%table%", sbTable.toString()).replace("%pagination%", "");
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private static final String buildCastleTooltip(final List<String> names) {
		if (names.isEmpty())
			return "\"None\"";
		return "\"" + String.join("\n - ", names) + "\"";
	}

	private static final int MAX_CLASS_NAME_LENGTH = 14;
	private static final int ABBREV_PREFIX_LENGTH = 4;
	private static final String shortenClassName(final String name) {
		if (name == null || name.length() <= MAX_CLASS_NAME_LENGTH)
			return name;

		final int lastSpace = name.lastIndexOf(' ');
		if (lastSpace <= 0)
			return name; // single word — don't mangle it

		final String lastWord = name.substring(lastSpace + 1);
		final String[] leading = name.substring(0, lastSpace).split(" ");
		final StringBuilder sb = new StringBuilder(name.length());
		for (final String word : leading) {
			if (word.isEmpty())
				continue;
			if (word.length() > ABBREV_PREFIX_LENGTH)
				sb.append(word, 0, ABBREV_PREFIX_LENGTH).append('.');
			else
				sb.append(word);
			sb.append(' ');
		}
		sb.append(lastWord);
		return sb.toString();
	}

	private static final String buildOlympiadClassList(final int activeClassId) {
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=736 cellpadding=0 cellspacing=0>");
		final ClassListData classList = ClassListData.getInstance();
		for (int i = 0; i < OLYMPIAD_CLASS_IDS.length; i++) {
			final ClassInfoHolder cid = classList.getClass(OLYMPIAD_CLASS_IDS[i]);
			if (i % 8 == 0)
				sb.append("<tr>");
			sb.append("<td width=92>");
			appendClassButton(sb, cid.getClassId().getId(), shortenClassName(cid.getClassName()), cid.getClassId().getId() == activeClassId);
			sb.append("</td>");
			if ((i + 1) % 8 == 0 || i == OLYMPIAD_CLASS_IDS.length - 1)
				sb.append("</tr>");
		}
		sb.append("</table>");
		return sb.toString();
	}

	private static void appendClassButton(final StringBuilder sb, final int classId, final String name, final boolean active) {
		final String fore = active ? CLASS_GREEN_FORE : CLASS_BROWN_FORE;
		final String back = active ? CLASS_GREEN_BACK : CLASS_BROWN_BACK;
		final String action = active ? " " : "bypass -h _bbsrank_olympiad_class;" + classId;
		sb.append("<button action=\"").append(action).append("\" value=\"").append(name).append("\" width=92 height=20 fore=\"").append(fore).append("\" back=\"").append(back).append("\">");
	}

	private static final String getRankIcon(final int rank) {
		return switch (rank) {
			case 1 -> "<img src=\"L2UI_Emerge.html.1stSmall\" width=20 height=20>";
			case 2 -> "<img src=\"L2UI_Emerge.html.2ndSmall\" width=20 height=20>";
			case 3 -> "<img src=\"L2UI_Emerge.html.3rdSmall\" width=20 height=20>";
			default -> String.valueOf(rank);
		};
	}

	private static final String buildPagination(final int page, final int totalPages) {
		final String btnCurrent = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_current.html");
		final String btnPage = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_page.html");
		final String btnPrev = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_prev.html");
		final String btnNext = HtmCache.getInstance().getHtm(null, HTML_DIR + "pagination_button_next.html");
		final StringBuilder pagination = new StringBuilder();
		pagination.append("<table width=776 cellpadding=0 cellspacing=0>");
		pagination.append("<tr><td align=center><table width=").append(Math.min(totalPages, 10) * 28).append(">");
		pagination.append("<tr>");
		if (page > 1) {
			pagination.append(btnPrev.replace("%page%", String.valueOf(page - 1)));
		}
		final int startPage = Math.max(1, page - 4);
		final int endPage = Math.min(totalPages, startPage + 9);
		for (int i = startPage; i <= endPage; i++) {
			if (i == page) {
				pagination.append(btnCurrent.replace("%page%", String.valueOf(i)));
				continue;
			}
			pagination.append(btnPage.replace("%page%", String.valueOf(i)));
		}
		if (page < totalPages) {
			pagination.append(btnNext.replace("%page%", String.valueOf(page + 1)));
		}
		pagination.append("</tr></table></td></tr></table>");
		return pagination.toString();
	}
}