package handlers.communityboard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.commons.time.TimeUtil;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.actor.Attackable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.GrandBoss;
import org.syphercore.gameserver.model.actor.instance.RaidBoss;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.events.Containers;
import org.syphercore.gameserver.model.events.EventType;
import org.syphercore.gameserver.model.events.impl.creature.npc.OnAttackableKill;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerItemAdd;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLevelChanged;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerLogin;
import org.syphercore.gameserver.model.events.impl.creature.player.OnPlayerPvPKill;
import org.syphercore.gameserver.model.events.impl.olympiad.OnOlympiadMatchResult;
import org.syphercore.gameserver.model.events.listeners.ConsumerEventListener;
import org.syphercore.gameserver.model.item.ItemTemplate;

/**
 * Community Board achievements (Daily / Weekly / One-time).
 */
public class AchievsBoard implements IParseBoardHandler {
	// ACHIEVEMENTS TEMPORARILY DISABLED FOR ECLIPSE LAUNCH
	// SYSTEM PRESERVED FOR FUTURE REWORK
	private static final boolean ACHIEVEMENTS_UI_DISABLED = true;

	private static final String[] COMMANDS = {
		"_bbsachiev"
	};

	private static final String HTML_DIR = "data/html/CommunityBoard/Custom/achievs/";
	private static final String DISABLED_HTML = HTML_DIR + "achievs_disabled.html";
	private static final String PAGINATION_HTML_DIR = "data/html/CommunityBoard/Custom/boss/";
	private static final String PAGINATION_ACTION = "bypass -h _bbsachiev;page;%page%";

	private static final String QV_TAB = "@achiev_tab";
	private static final String QV_SEL = "@achiev_sel";
	private static final String QV_PAGE = "@achiev_page";

	private static final String GREEN_FORE = "L2UI_Emerge.html.SimpleBtnGreen";
	private static final String GREEN_BACK = "L2UI_Emerge.html.SimpleBtnGreen_Down";
	private static final String BROWN_FORE = "L2UI_Emerge.html.SimpleBtnBrown";
	private static final String BROWN_BACK = "L2UI_Emerge.html.SimpleBtnBrown_Down";
	private static final String ROW_BG_A = "L2UI_Emerge.html.Bg4";
	private static final String ROW_BG_B = "L2UI_Emerge.html.Bg3";
	private static final String ROW_BG_SEL = "L2UI_Emerge.html.SimpleBtnBrown_Down";
	private static final String PROGRESS_FILL = "L2UI_Emerge.html.SimpleBtnBrown";

	private static final int LIST_BAR_WIDTH = 168;
	private static final int DETAIL_BAR_WIDTH = 280;

	private static final int PER_PAGE = 7;
	private static final int EVENT_WIN_MEDAL_ID = 6393;
	private static final int MIN_MONSTER_LEVEL = 75;

	private static final int BOSS_ANTHARAS = 29068;
	private static final int BOSS_VALAKAS = 29028;
	private static final int BOSS_BAIUM = 29020;

	private static AchievsBoard _instance;

	private enum Tab {
		DAILY,
		WEEKLY,
		ONETIME
	}

	private enum MissionType {
		DAILY,
		WEEKLY,
		ONETIME
	}

	private enum TrackKind {
		MONSTER_LEVEL,
		RAID_BOSS,
		EPIC_BOSS,
		PVP_KILL,
		OLYMPIAD_MATCH,
		OLYMPIAD_WIN,
		EVENT_WIN,
		ZONE_MONASTERY,
		ZONE_PRIMEVAL,
		LEVEL,
		NOBLE,
		SUBCLASS,
		GRAND_BOSS
	}

	private static final class Mission {
		final int id;
		final MissionType type;
		final String name;
		final String requirement;
		final int goal;
		final TrackKind track;
		final int trackParam;
		final int rewardItemId;
		final long rewardCount;

		Mission(final int id, final MissionType type, final String name, final String requirement, final int goal, final TrackKind track, final int trackParam, final int rewardItemId, final long rewardCount) {
			this.id = id;
			this.type = type;
			this.name = name;
			this.requirement = requirement;
			this.goal = goal;
			this.track = track;
			this.trackParam = trackParam;
			this.rewardItemId = rewardItemId;
			this.rewardCount = rewardCount;
		}
	}

	private static final Mission[] MISSIONS = {
		new Mission(1, MissionType.DAILY, "Monster Exterminator", "Kill 2,000 monsters level 75 or higher.", 2000, TrackKind.MONSTER_LEVEL, MIN_MONSTER_LEVEL, 57, 750_000),
		new Mission(2, MissionType.DAILY, "Raid Hunter", "Defeat 1 raid boss.", 1, TrackKind.RAID_BOSS, 0, 1538, 5),
		new Mission(3, MissionType.DAILY, "Battlefield Recruit", "Kill 3 players in PvP.", 3, TrackKind.PVP_KILL, 0, 728, 50),
		new Mission(4, MissionType.DAILY, "Olympiad Trial", "Participate in 10 Olympiad matches.", 10, TrackKind.OLYMPIAD_MATCH, 0, 3936, 3),
		new Mission(5, MissionType.DAILY, "Silence Breaker", "Kill 300 monsters in Monastery of Silence.", 300, TrackKind.ZONE_MONASTERY, 0, 57, 500_000),
		new Mission(6, MissionType.DAILY, "Primeval Hunter", "Kill 300 monsters on Primeval Isle.", 300, TrackKind.ZONE_PRIMEVAL, 0, 57, 500_000),

		new Mission(11, MissionType.WEEKLY, "Epic Slayer", "Defeat 1 epic boss.", 1, TrackKind.EPIC_BOSS, 0, 2132, 3),
		new Mission(12, MissionType.WEEKLY, "Event Champion", "Win 5 automated events.", 5, TrackKind.EVENT_WIN, 0, 1538, 10),
		new Mission(13, MissionType.WEEKLY, "PvP Dominator", "Kill 200 players in PvP.", 200, TrackKind.PVP_KILL, 0, 57, 3_000_000),
		new Mission(14, MissionType.WEEKLY, "Olympiad Veteran", "Win 20 Olympiad matches.", 20, TrackKind.OLYMPIAD_WIN, 0, 947, 1),
		new Mission(15, MissionType.WEEKLY, "World Hunter", "Kill 10,000 monsters.", 10000, TrackKind.MONSTER_LEVEL, 1, 954, 2),

		new Mission(21, MissionType.ONETIME, "Become Noblesse", "Obtain Noblesse status.", 1, TrackKind.NOBLE, 0, 57, 5_000_000),
		new Mission(22, MissionType.ONETIME, "Reach Level 80", "Reach character level 80.", 80, TrackKind.LEVEL, 80, 1538, 15),
		new Mission(23, MissionType.ONETIME, "Obtain Subclass", "Add a subclass to your character.", 1, TrackKind.SUBCLASS, 0, 2131, 5),
		new Mission(24, MissionType.ONETIME, "Defeat Antharas", "Slay the dragon Antharas.", 1, TrackKind.GRAND_BOSS, BOSS_ANTHARAS, 57, 8_000_000),
		new Mission(25, MissionType.ONETIME, "Defeat Valakas", "Slay the dragon Valakas.", 1, TrackKind.GRAND_BOSS, BOSS_VALAKAS, 57, 8_000_000),
		new Mission(26, MissionType.ONETIME, "Defeat Baium", "Slay Emperor Baium.", 1, TrackKind.GRAND_BOSS, BOSS_BAIUM, 57, 8_000_000),
	};

	private static final Map<Integer, Mission> MISSION_BY_ID = new ConcurrentHashMap<>();

	static {
		for (final Mission mission : MISSIONS) {
			MISSION_BY_ID.put(mission.id, mission);
		}
	}

	private final Map<Integer, Map<Integer, PlayerMissionState>> _cache = new ConcurrentHashMap<>();

	private static final class PlayerMissionState {
		int progress;
		boolean claimed;
		long periodKey;
	}

	public AchievsBoard() {
		_instance = this;
		initListeners();
	}

	public static AchievsBoard getInstance() {
		return _instance;
	}

	private void initListeners() {
		Containers.Monsters().addListener(new ConsumerEventListener(Containers.Monsters(), EventType.ON_ATTACKABLE_KILL, (OnAttackableKill event) -> onAttackableKill(event), this));
		Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_PVP_KILL, (OnPlayerPvPKill event) -> onPlayerPvPKill(event), this));
		Containers.Global().addListener(new ConsumerEventListener(Containers.Global(), EventType.ON_OLYMPIAD_MATCH_RESULT, (OnOlympiadMatchResult event) -> onOlympiadMatchResult(event), this));
		Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_ITEM_ADD, (OnPlayerItemAdd event) -> onPlayerItemAdd(event), this));
		Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_LEVEL_CHANGED, (OnPlayerLevelChanged event) -> onPlayerLevelChanged(event), this));
		Containers.Players().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_LOGIN, (OnPlayerLogin event) -> onPlayerLogin(event), this));
	}

	@Override
	public String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	@Override
	public boolean parseCommunityBoardCommand(final String command, final Player player) {
		if (!command.startsWith(COMMANDS[0])) {
			return false;
		}
		// ACHIEVEMENTS TEMPORARILY DISABLED FOR ECLIPSE LAUNCH
		// SYSTEM PRESERVED FOR FUTURE REWORK
		if (ACHIEVEMENTS_UI_DISABLED) {
			showDisabledBoard(player);
			return true;
		}
		try {
			final String[] parts = command.split(";", 4);
			if (parts.length < 2) {
				showBoard(player);
				return true;
			}
			return switch (parts[1]) {
				case "tab" -> {
					if (parts.length < 3) {
						yield false;
					}
					final Tab tab = parseTab(parts[2]);
					player.getQuickVariables().set(QV_TAB, tab.ordinal());
					player.getQuickVariables().set(QV_PAGE, 1);
					final Mission first = firstMission(tab);
					if (first != null) {
						player.getQuickVariables().set(QV_SEL, first.id);
					}
					showBoard(player);
					yield true;
				}
				case "select" -> {
					if (parts.length < 3) {
						yield false;
					}
					final int id = parseInt(parts[2], -1);
					if (MISSION_BY_ID.get(id) == null) {
						yield false;
					}
					player.getQuickVariables().set(QV_SEL, id);
					showBoard(player);
					yield true;
				}
				case "claim" -> {
					if (parts.length < 3) {
						yield false;
					}
					final int id = parseInt(parts[2], -1);
					claimReward(player, id);
					showBoard(player);
					yield true;
				}
				case "page" -> {
					if (parts.length < 3) {
						yield false;
					}
					final int page = parseInt(parts[2], -1);
					if (page < 1) {
						yield false;
					}
					player.getQuickVariables().set(QV_PAGE, page);
					showBoard(player);
					yield true;
				}
				default -> false;
			};
		} catch (final Exception e) {
			player.sendMessage("Achievements board error.");
			return false;
		}
	}

	private void showDisabledBoard(final Player player) {
		String html = HtmCache.getInstance().getHtm(player, DISABLED_HTML);
		if (html == null) {
			html = "<html><body><br><center><font name=\"hs9\" color=fbb655>Achievements System</font><br><br><font color=b8b8b8>The Achievements System is currently disabled.</font><br><br><button value=\"Back to Home\" action=\"bypass -h _bbshome\" width=220 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"></center></body></html>";
		}
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showBoard(final Player player) {
		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "achievs.html");
		if (html == null) {
			html = "<html><body><br><center>Achievements page missing.</center></body></html>";
			CommunityBoardHandler.separateAndSend(html, player);
			return;
		}

		final Tab tab = tabFromPlayer(player);
		final int selectedId = resolveSelection(player, tab);
		player.getQuickVariables().set(QV_SEL, selectedId);

		final List<Mission> tabMissions = missionsForTab(tab);
		final int totalPages = Math.max(1, (int) Math.ceil((double) tabMissions.size() / PER_PAGE));
		final int page = Math.min(Math.max(1, player.getQuickVariables().getInt(QV_PAGE)), totalPages);
		player.getQuickVariables().set(QV_PAGE, page);

		final int start = (page - 1) * PER_PAGE;
		final int end = Math.min(start + PER_PAGE, tabMissions.size());

		html = html.replace("%subtabs%", buildSubTabs(tab)).replace("%mission_list%", buildLeftPanel(player, tabMissions, start, end, selectedId, page, totalPages)).replace("%mission_details%", buildMissionDetails(player, MISSION_BY_ID.get(selectedId)));
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private static final String buildSubTabs(final Tab active) {
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=736 height=30 cellpadding=0 cellspacing=0>");
		sb.append("<tr><td width=8></td>");
		appendSubTab(sb, "Daily", Tab.DAILY, active);
		sb.append("<td width=8></td>");
		appendSubTab(sb, "Weekly", Tab.WEEKLY, active);
		sb.append("<td width=8></td>");
		appendSubTab(sb, "One-time", Tab.ONETIME, active);
		sb.append("<td width=8></td></tr></table>");
		return sb.toString();
	}

	private static final void appendSubTab(final StringBuilder sb, final String label, final Tab tab, final Tab active) {
		final boolean on = tab == active;
		sb.append("<td width=110 align=center><button action=\"").append(on ? " " : "bypass -h _bbsachiev;tab;" + tab.name().toLowerCase()).append("\" value=\"").append(label).append("\" width=110 height=22 fore=\"").append(on ? GREEN_FORE : BROWN_FORE).append("\" back=\"").append(on ? GREEN_BACK : BROWN_BACK).append("\"></td>");
	}

	private final String buildLeftPanel(final Player player, final List<Mission> missions, final int start, final int end, final int selectedId, final int page, final int totalPages) {
		final StringBuilder sb = new StringBuilder();
		sb.append(buildMissionList(player, missions, start, end, selectedId));
		sb.append("<table width=400 cellpadding=0 cellspacing=0><tr><td height=8></td></tr></table>");
		sb.append(buildPagination(page, totalPages));
		return sb.toString();
	}

	private final String buildMissionList(final Player player, final List<Mission> missions, final int start, final int end, final int selectedId) {
		final String rowTemplate = HtmCache.getInstance().getHtm(player, HTML_DIR + "list_row.html");
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=400 height=24 cellpadding=0 cellspacing=0 background=L2UI_Emerge.html.Bg3>");
		sb.append("<tr><td width=10></td><td width=198><font name=hs9 color=fbb655>Mission name</font></td><td width=182 align=right><font name=hs9 color=fbb655>Status</font></td><td width=10></td></tr>");
		sb.append("</table>");
		sb.append("<table width=400 cellpadding=0 cellspacing=0><tr><td height=2></td></tr></table>");

		if (rowTemplate == null) {
			sb.append("<br><center><font color=FF0000>Mission list template missing.</font></center>");
			return sb.toString();
		}

		int row = 0;
		for (int i = start; i < end; i++) {
			final Mission mission = missions.get(i);
			final PlayerMissionState state = getState(player, mission);
			final int progress = effectiveProgress(player, mission, state);
			final boolean selected = mission.id == selectedId;
			final String rowBg = selected ? ROW_BG_SEL : ((row % 2 == 0) ? ROW_BG_A : ROW_BG_B);
			final String nameColor = selected ? "fbb655" : "ffffff";
			sb.append(rowTemplate.replace("%row_bg%", rowBg).replace("%mission_id%", Integer.toString(mission.id)).replace("%mission_name%", mission.name).replace("%name_color%", nameColor).replace("%progress_text%", formatProgress(progress, mission.goal)).replace("%progress_bar%", progressBar(progress, mission.goal, LIST_BAR_WIDTH, 6)));
			sb.append("<table width=400 cellpadding=0 cellspacing=0><tr><td height=2></td></tr></table>");
			row++;
		}
		return sb.toString();
	}

	private final String buildMissionDetails(final Player player, final Mission mission) {
		if (mission == null) {
			return "<table width=324 height=380 cellpadding=0 cellspacing=0><tr><td align=center valign=middle><font name=hs9 color=b5a483>Select a mission.</font></td></tr></table>";
		}

		String panel = HtmCache.getInstance().getHtm(player, HTML_DIR + "detail_panel.html");
		if (panel == null) {
			return "<table width=324 height=380 cellpadding=0 cellspacing=0><tr><td align=center><font color=FF0000>Detail template missing.</font></td></tr></table>";
		}

		final PlayerMissionState state = getState(player, mission);
		final int progress = effectiveProgress(player, mission, state);
		final boolean complete = progress >= mission.goal;
		final boolean claimed = state.claimed;
		final ItemTemplate item = ItemData.getInstance().getTemplate(mission.rewardItemId);
		final String icon = (item != null && item.getIcon() != null) ? item.getIcon() : "icon.etc_question_mark_i00";

		final String typeLabel = switch (mission.type) {
			case DAILY -> "Daily Mission";
			case WEEKLY -> "Weekly Mission";
			case ONETIME -> "One-time Achievement";
		};

		final String timeLeftBlock = mission.type != MissionType.ONETIME ? buildTimeLeftBlock(mission.type) : "";

		panel = panel.replace("%title%", mission.name).replace("%category%", typeLabel).replace("%requirement%", mission.requirement).replace("%progress_text%", formatProgress(progress, mission.goal)).replace("%progress_bar%", progressBar(progress, mission.goal, DETAIL_BAR_WIDTH, 10)).replace("%time_left_block%", timeLeftBlock).replace("%reward_icon%", icon).replace("%reward_count%", Long.toString(mission.rewardCount)).replace("%claim_button%", claimButton(mission.id, complete, claimed, item != null));
		return panel;
	}

	private static final String buildTimeLeftBlock(final MissionType type) {
		return "<tr><td height=10></td></tr><tr><td width=324><table width=324 cellpadding=0 cellspacing=0><tr>"
			+ "<td width=18 valign=top><button width=16 height=16 back=\"icon.etc_recipe_blue_i00\" fore=\"icon.etc_recipe_blue_i00\" value=\" \"></td>"
			+ "<td width=306 valign=top><font name=hs9 color=fbb655>Time Left</font><br1><font name=hs9 color=ffffff>" + formatTimeLeft(type) + "</font></td>"
			+ "</tr></table></td></tr>";
	}

	private static final String claimButton(final int missionId, final boolean complete, final boolean claimed, final boolean validReward) {
		if (!validReward) {
			return "<button value=\"Invalid Reward\" action=\" \" width=120 height=22 fore=\"" + BROWN_FORE + "\" back=\"" + BROWN_BACK + "\">";
		}
		if (claimed) {
			return "<button value=\"Claimed\" action=\" \" width=120 height=22 fore=\"" + BROWN_FORE + "\" back=\"" + BROWN_BACK + "\">";
		}
		if (complete) {
			return "<button value=\"Claim Reward\" action=\"bypass -h _bbsachiev;claim;" + missionId + "\" width=120 height=22 fore=\"" + GREEN_FORE + "\" back=\"" + GREEN_BACK + "\">";
		}
		return "<button value=\"In Progress\" action=\" \" width=120 height=22 fore=\"" + BROWN_FORE + "\" back=\"" + BROWN_BACK + "\">";
	}

	private void claimReward(final Player player, final int missionId) {
		final Mission mission = MISSION_BY_ID.get(missionId);
		if (mission == null) {
			return;
		}
		final PlayerMissionState state = getState(player, mission);
		refreshPeriod(state, mission.type);

		if (state.claimed) {
			player.sendMessage("Reward already claimed.");
			return;
		}
		final int progress = effectiveProgress(player, mission, state);
		if (progress < mission.goal) {
			player.sendMessage("Mission not completed yet.");
			return;
		}
		final ItemTemplate reward = ItemData.getInstance().getTemplate(mission.rewardItemId);
		if (reward == null) {
			player.sendMessage("Reward item is not configured.");
			return;
		}
		if (!player.getInventory().validateCapacityByItemId(mission.rewardItemId, mission.rewardCount) || !player.getInventory().validateWeightByItemId(mission.rewardItemId, mission.rewardCount)) {
			player.sendMessage("Not enough inventory space.");
			return;
		}
		player.addItem("Achievs", mission.rewardItemId, mission.rewardCount, player, true);
		state.claimed = true;
		if (mission.type == MissionType.ONETIME) {
			state.progress = mission.goal;
		}
		saveState(player.getObjectId(), mission.id, state);
		player.sendMessage("Achievement reward received.");
	}

	private void onAttackableKill(final OnAttackableKill event) {
		final Player player = event.getAttacker();
		final Attackable monster = event.getTarget();
		if ((player == null) || (monster == null) || monster.isRaidMinion()) {
			return;
		}

		final int npcId = monster.getId();
		final int level = monster.getLevel();
		final boolean grandBoss = isGrandBoss(monster);
		final boolean raidBoss = isRaidBoss(monster);

		for (final Mission mission : MISSIONS) {
			switch (mission.track) {
				case MONSTER_LEVEL -> {
					if (mission.trackParam <= 1 || level >= mission.trackParam) {
						addProgress(player, mission, 1);
					}
				}
				case RAID_BOSS -> {
					if (raidBoss) {
						addProgress(player, mission, 1);
					}
				}
				case EPIC_BOSS -> {
					if (grandBoss) {
						addProgress(player, mission, 1);
					}
				}
				case GRAND_BOSS -> {
					if (grandBoss && (npcId == mission.trackParam)) {
						addProgress(player, mission, 1);
					}
				}
				case ZONE_MONASTERY -> {
					if (isMonasteryOfSilence(player)) {
						addProgress(player, mission, 1);
					}
				}
				case ZONE_PRIMEVAL -> {
					if (isPrimevalIsle(player)) {
						addProgress(player, mission, 1);
					}
				}
				default -> {
				}
			}
		}
	}

	private void onPlayerPvPKill(final OnPlayerPvPKill event) {
		final Player killer = event.getPlayer();
		if (killer == null) {
			return;
		}
		for (final Mission mission : MISSIONS) {
			if (mission.track == TrackKind.PVP_KILL) {
				addProgress(killer, mission, 1);
			}
		}
	}

	private void onOlympiadMatchResult(final OnOlympiadMatchResult event) {
		if (event.getWinner() != null) {
			progressOlympiad(event.getWinner().getObjectId(), true, true);
		}
		if (event.getLoser() != null) {
			progressOlympiad(event.getLoser().getObjectId(), true, false);
		}
	}

	private void progressOlympiad(final int objectId, final boolean matchPlayed, final boolean won) {
		final Player player = World.getInstance().getPlayer(objectId);
		for (final Mission mission : MISSIONS) {
			if (mission.track == TrackKind.OLYMPIAD_MATCH && matchPlayed) {
				if (player != null) {
					addProgress(player, mission, 1);
				}
				else {
					addProgressOffline(objectId, mission, 1);
				}
			}
			if (mission.track == TrackKind.OLYMPIAD_WIN && won) {
				if (player != null) {
					addProgress(player, mission, 1);
				}
				else {
					addProgressOffline(objectId, mission, 1);
				}
			}
		}
	}

	private void addProgressOffline(final int charId, final Mission mission, final int amount) {
		final Map<Integer, PlayerMissionState> charMap = _cache.computeIfAbsent(charId, k -> new ConcurrentHashMap<>());
		PlayerMissionState state = charMap.get(mission.id);
		if (state == null) {
			state = loadState(charId, mission.id);
			if (state == null) {
				state = new PlayerMissionState();
			}
			charMap.put(mission.id, state);
		}
		refreshPeriod(state, mission.type);
		if (state.claimed || state.progress >= mission.goal) {
			return;
		}
		state.progress = Math.min(mission.goal, state.progress + amount);
		saveState(charId, mission.id, state);
	}

	private void onPlayerItemAdd(final OnPlayerItemAdd event) {
		final Player player = event.getPlayer();
		if ((player == null) || (event.getItem().getId() != EVENT_WIN_MEDAL_ID) || !player.isOnEvent()) {
			return;
		}
		for (final Mission mission : MISSIONS) {
			if (mission.track == TrackKind.EVENT_WIN) {
				addProgress(player, mission, 1);
			}
		}
	}

	private void onPlayerLevelChanged(final OnPlayerLevelChanged event) {
		checkStateMissions(event.getPlayer());
	}

	private void onPlayerLogin(final OnPlayerLogin event) {
		checkStateMissions(event.getPlayer());
	}

	private void checkStateMissions(final Player player) {
		if (player == null) {
			return;
		}
		for (final Mission mission : MISSIONS) {
			switch (mission.track) {
				case LEVEL -> {
					if (player.getLevel() >= mission.trackParam) {
						setProgressAtLeast(player, mission, mission.goal);
					}
				}
				case NOBLE -> {
					if (player.isNoble()) {
						setProgressAtLeast(player, mission, mission.goal);
					}
				}
				case SUBCLASS -> {
					if (player.getSubClasses().size() >= 2) {
						setProgressAtLeast(player, mission, mission.goal);
					}
				}
				default -> {
				}
			}
		}
	}

	private void addProgress(final Player player, final Mission mission, final int amount) {
		if (amount <= 0) {
			return;
		}
		final PlayerMissionState state = getState(player, mission);
		if (state.claimed && mission.type == MissionType.ONETIME) {
			return;
		}
		refreshPeriod(state, mission.type);
		if (state.claimed) {
			return;
		}
		final int cap = mission.goal;
		if (state.progress >= cap) {
			return;
		}
		state.progress = Math.min(cap, state.progress + amount);
		saveState(player.getObjectId(), mission.id, state);
	}

	private void setProgressAtLeast(final Player player, final Mission mission, final int value) {
		final PlayerMissionState state = getState(player, mission);
		if (state.claimed) {
			return;
		}
		refreshPeriod(state, mission.type);
		if (state.progress < value) {
			state.progress = Math.min(mission.goal, value);
			saveState(player.getObjectId(), mission.id, state);
		}
	}

	private int effectiveProgress(final Player player, final Mission mission, final PlayerMissionState state) {
		refreshPeriod(state, mission.type);
		if (mission.track == TrackKind.LEVEL) {
			return Math.min(mission.goal, Math.max(state.progress, player.getLevel()));
		}
		if (mission.track == TrackKind.NOBLE && player.isNoble()) {
			return mission.goal;
		}
		if (mission.track == TrackKind.SUBCLASS && player.getSubClasses().size() >= 2) {
			return mission.goal;
		}
		return Math.min(mission.goal, state.progress);
	}

	private PlayerMissionState getState(final Player player, final Mission mission) {
		final int charId = player.getObjectId();
		final Map<Integer, PlayerMissionState> charMap = _cache.computeIfAbsent(charId, k -> new ConcurrentHashMap<>());
		PlayerMissionState state = charMap.get(mission.id);
		if (state == null) {
			state = loadState(charId, mission.id);
			if (state == null) {
				state = new PlayerMissionState();
			}
			refreshPeriod(state, mission.type);
			charMap.put(mission.id, state);
		}
		else {
			refreshPeriod(state, mission.type);
		}
		return state;
	}

	private void refreshPeriod(final PlayerMissionState state, final MissionType type) {
		final long key = periodKey(type);
		if (type == MissionType.ONETIME) {
			return;
		}
		if (state.periodKey != key) {
			state.periodKey = key;
			state.progress = 0;
			state.claimed = false;
		}
	}

	private static long periodKey(final MissionType type) {
		final Calendar now = Calendar.getInstance();
		final Calendar anchor = Calendar.getInstance();
		anchor.set(Calendar.HOUR_OF_DAY, 6);
		anchor.set(Calendar.MINUTE, 30);
		anchor.set(Calendar.SECOND, 0);
		anchor.set(Calendar.MILLISECOND, 0);
		if (now.before(anchor)) {
			anchor.add(Calendar.DAY_OF_MONTH, -1);
		}
		if (type == MissionType.WEEKLY) {
			while (anchor.get(Calendar.DAY_OF_WEEK) != Calendar.WEDNESDAY) {
				anchor.add(Calendar.DAY_OF_MONTH, -1);
			}
			return anchor.getTimeInMillis() / TimeUnit.DAYS.toMillis(1);
		}
		return anchor.getTimeInMillis() / TimeUnit.DAYS.toMillis(1);
	}

	private static long nextResetMillis(final MissionType type) {
		if (type == MissionType.WEEKLY) {
			final Calendar cal = Calendar.getInstance();
			cal.set(Calendar.HOUR_OF_DAY, 6);
			cal.set(Calendar.MINUTE, 30);
			cal.set(Calendar.SECOND, 0);
			cal.set(Calendar.MILLISECOND, 0);
			int days = Calendar.WEDNESDAY - cal.get(Calendar.DAY_OF_WEEK);
			if (days <= 0) {
				days += 7;
			}
			if (days == 7 && cal.getTimeInMillis() <= System.currentTimeMillis()) {
				days = 0;
			}
			cal.add(Calendar.DAY_OF_MONTH, days);
			if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
				cal.add(Calendar.DAY_OF_MONTH, 7);
			}
			return cal.getTimeInMillis();
		}
		return TimeUtil.getNextTime(6, 30).getTimeInMillis();
	}

	private static final String formatTimeLeft(final MissionType type) {
		final long diff = Math.max(0, nextResetMillis(type) - System.currentTimeMillis());
		final long hours = TimeUnit.MILLISECONDS.toHours(diff);
		final long mins = TimeUnit.MILLISECONDS.toMinutes(diff) % 60;
		if (hours > 24) {
			final long days = hours / 24;
			return days + "d " + (hours % 24) + "h";
		}
		if (hours > 0) {
			return hours + "h " + mins + "m";
		}
		return mins + "m";
	}

	private static final String formatProgress(final int current, final int max) {
		return current + " / " + max;
	}

	private static final String progressBar(final int current, final int max, final int width, final int height) {
		final int pct = max <= 0 ? 0 : Math.min(100, (int) ((current * 100L) / max));
		final int fill = pct <= 0 ? 0 : Math.max(2, width * pct / 100);
		final int empty = Math.max(0, width - fill);
		return "<table width=" + width + " height=" + height + " cellpadding=0 cellspacing=0 background=L2UI_Emerge.html.Bg3><tr><td width=" + fill + " height=" + height + " background=" + PROGRESS_FILL + "></td><td width=" + empty + " height=" + height + "></td></tr></table>";
	}

	private static boolean isGrandBoss(final Attackable monster) {
		return (monster instanceof GrandBoss) || monster.getTemplate().isType("GrandBoss");
	}

	private static boolean isRaidBoss(final Attackable monster) {
		if (monster.isRaidMinion() || isGrandBoss(monster)) {
			return false;
		}
		if (monster instanceof RaidBoss) {
			return true;
		}
		final NpcTemplate template = monster.getTemplate();
		return (template != null) && template.isType("RaidBoss") && monster.isRaid();
	}

	private static final boolean isMonasteryOfSilence(final Player player) {
		final int x = player.getX();
		final int y = player.getY();
		return x >= 108000 && x <= 120500 && y >= -85500 && y <= -75500;
	}

	private static final boolean isPrimevalIsle(final Player player) {
		final int x = player.getX();
		final int y = player.getY();
		return x >= 8000 && x <= 24000 && y >= -27000 && y <= -12000;
	}

	private static final List<Mission> missionsForTab(final Tab tab) {
		final List<Mission> list = new ArrayList<>();
		for (final Mission mission : MISSIONS) {
			if (tab == Tab.DAILY && mission.type == MissionType.DAILY) {
				list.add(mission);
			}
			else if (tab == Tab.WEEKLY && mission.type == MissionType.WEEKLY) {
				list.add(mission);
			}
			else if (tab == Tab.ONETIME && mission.type == MissionType.ONETIME) {
				list.add(mission);
			}
		}
		return list;
	}

	private static final Mission firstMission(final Tab tab) {
		final List<Mission> list = missionsForTab(tab);
		return list.isEmpty() ? null : list.get(0);
	}

	private static final Tab tabFromPlayer(final Player player) {
		final int ord = player.getQuickVariables().getInt(QV_TAB);
		return ord >= 0 && ord < Tab.values().length ? Tab.values()[ord] : Tab.DAILY;
	}

	private static final int resolveSelection(final Player player, final Tab tab) {
		final int stored = player.getQuickVariables().getInt(QV_SEL);
		final Mission storedMission = MISSION_BY_ID.get(stored);
		if (storedMission != null && tabMatches(storedMission, tab)) {
			return stored;
		}
		final Mission first = firstMission(tab);
		return first != null ? first.id : 0;
	}

	private static final boolean tabMatches(final Mission mission, final Tab tab) {
		return switch (tab) {
			case DAILY -> mission.type == MissionType.DAILY;
			case WEEKLY -> mission.type == MissionType.WEEKLY;
			case ONETIME -> mission.type == MissionType.ONETIME;
		};
	}

	private static final Tab parseTab(final String raw) {
		return switch (raw.toLowerCase()) {
			case "weekly" -> Tab.WEEKLY;
			case "onetime", "one-time", "one_time" -> Tab.ONETIME;
			default -> Tab.DAILY;
		};
	}

	private PlayerMissionState loadState(final int charId, final int missionId) {
		try (Connection con = DatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement("SELECT progress, claimed, periodKey FROM character_achievs WHERE charId=? AND missionId=?")) {
			ps.setInt(1, charId);
			ps.setInt(2, missionId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					final PlayerMissionState state = new PlayerMissionState();
					state.progress = rs.getInt("progress");
					state.claimed = rs.getInt("claimed") == 1;
					state.periodKey = rs.getLong("periodKey");
					return state;
				}
			}
		} catch (final Exception ignored) {
		}
		return null;
	}

	private void saveState(final int charId, final int missionId, final PlayerMissionState state) {
		try (Connection con = DatabaseFactory.getConnection(); PreparedStatement ps = con.prepareStatement("REPLACE INTO character_achievs (charId, missionId, progress, claimed, periodKey) VALUES (?,?,?,?,?)")) {
			ps.setInt(1, charId);
			ps.setInt(2, missionId);
			ps.setInt(3, state.progress);
			ps.setInt(4, state.claimed ? 1 : 0);
			ps.setLong(5, state.periodKey);
			ps.execute();
		} catch (final Exception ignored) {
		}
	}

	private static final String buildPagination(final int page, final int totalPages) {
		if (totalPages <= 1) {
			return "";
		}
		String btnCurrent = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_current.html");
		String btnPage = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_page.html");
		String btnPrev = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_prev.html");
		String btnNext = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_next.html");
		if (btnCurrent == null || btnPage == null || btnPrev == null || btnNext == null) {
			return "";
		}
		btnPage = btnPage.replace("bypass -h _bbsboss page %page%", PAGINATION_ACTION);
		btnPrev = btnPrev.replace("bypass -h _bbsboss page %page%", PAGINATION_ACTION);
		btnNext = btnNext.replace("bypass -h _bbsboss page %page%", PAGINATION_ACTION);
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=400 cellpadding=0 cellspacing=0><tr><td align=center><table width=").append(Math.min(totalPages, 10) * 28).append("><tr>");
		if (page > 1) {
			sb.append(btnPrev.replace("%page%", String.valueOf(page - 1)));
		}
		final int startPage = Math.max(1, page - 4);
		final int endPage = Math.min(totalPages, startPage + 9);
		for (int i = startPage; i <= endPage; i++) {
			if (i == page) {
				sb.append(btnCurrent.replace("%page%", String.valueOf(i)));
			}
			else {
				sb.append(btnPage.replace("%page%", String.valueOf(i)));
			}
		}
		if (page < totalPages) {
			sb.append(btnNext.replace("%page%", String.valueOf(page + 1)));
		}
		sb.append("</tr></table></td></tr></table>");
		return sb.toString();
	}

	private static final int parseInt(final String s, final int fallback) {
		try {
			return Integer.parseInt(s.trim());
		} catch (final NumberFormatException e) {
			return fallback;
		}
	}
}
