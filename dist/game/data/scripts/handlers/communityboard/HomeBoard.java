package handlers.communityboard;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Comparator;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BiPredicate;

import org.syphercore.Config;
import org.syphercore.commons.database.DatabaseFactory;
import org.syphercore.gameserver.model.holders.SubClassHolder;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.sql.ClanTable;
import org.syphercore.gameserver.data.xml.ClassListData;
import org.syphercore.gameserver.data.xml.ExperienceData;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.data.xml.MultisellData;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.VoteSiteData;
import org.syphercore.gameserver.enums.ClassId;
import org.syphercore.gameserver.enums.VoteSite;
import org.syphercore.gameserver.handler.BypassHandler;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.instancemanager.PcCafePointsManager;
import org.syphercore.gameserver.instancemanager.PremiumManager;
import org.syphercore.gameserver.instancemanager.SiegeManager;
import org.syphercore.gameserver.instancemanager.VoteManager;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Pet;
import org.syphercore.gameserver.model.actor.instance.VillageMaster;
import org.syphercore.gameserver.model.actor.instance.Warehouse;
import org.syphercore.gameserver.model.buylist.ProductList;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.siege.Siege;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.votesystem.RewardVote;
import org.syphercore.gameserver.model.votesystem.VoteSiteDef;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.serverpackets.BuyList;
import org.syphercore.gameserver.network.serverpackets.ExBuySellList;
import org.syphercore.gameserver.network.serverpackets.ExShowVariationCancelWindow;
import org.syphercore.gameserver.network.serverpackets.ExShowVariationMakeWindow;
import org.syphercore.gameserver.network.serverpackets.HennaEquipList;
import org.syphercore.gameserver.network.serverpackets.HennaRemoveList;
import org.syphercore.gameserver.network.serverpackets.MagicSkillUse;
import org.syphercore.gameserver.network.serverpackets.ShowBoard;
import org.syphercore.gameserver.taskmanager.GameTimeTaskManager;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.quest.Event;
import org.syphercore.gameserver.model.quest.Quest;

/**
 * Home board.
 * @author Dorn (_bbsevent / _bbseventreg Auto PvP CB hooks)
 */
public class HomeBoard implements IParseBoardHandler {
	private static final Logger LOGGER = Logger.getLogger(HomeBoard.class.getName());

	private static final String[] COMMANDS = {
		"_bbshome", "_bbstop", "_bbsmenu",
	};

	private static final String[] CUSTOM_COMMANDS = {
		Config.PREMIUM_SYSTEM_ENABLED && Config.COMMUNITY_PREMIUM_SYSTEM_ENABLED ? "_bbspremium" : null,
		Config.COMMUNITYBOARD_ENABLE_MULTISELLS ? "_bbsexcmultisell" : null,
		Config.COMMUNITYBOARD_ENABLE_MULTISELLS ? "_bbsmultisell" : null,
		Config.COMMUNITYBOARD_ENABLE_MULTISELLS ? "_bbssell" : null,
		Config.COMMUNITYBOARD_ENABLE_TELEPORTS ? "_bbsteleport" : null,
		Config.COMMUNITYBOARD_ENABLE_BUFFS ? "_bbsbuff" : null,
		Config.COMMUNITYBOARD_ENABLE_HEAL ? "_bbsheal" : null,
		Config.COMMUNITYBOARD_ENABLE_DELEVEL ? "_bbsdelevel" : null,
		"_bbsservice",
		"_bbsvote",
		"_bbsvoteclaim",
		"_bbsvoucher",
		"_bbsevent",
		"_bbseventreg"
	};

	/** Never usable in combat, whatever CommunityCombatDisabled says. */
	private static final List<String> SERVICE_COMMANDS = List.of("_bbsteleport", "_bbsbuff", "_bbsheal", "_bbsdelevel", "_bbsservice", "_bbssell");

	private static final String CUSTOM_PATH = "data/html/CommunityBoard/Custom/";
	private static final int BUFF_SECONDS = 3600;
	private static final int SELL_LIST = 423; // The list id that RequestSellItem accepts without a merchant.

	/** What each player looks at, to show it again when the menu is opened or closed. */
	private static final Map<Player, String> LAST_PAGES = Collections.synchronizedMap(new WeakHashMap<>());
	/** Players who opened the Useful Info list. It is closed at first. */
	private static final Set<Player> OPEN_MENUS = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));

	/** Village master functions of the Services pages. All of them check the player's rights themselves. */
	private static final Set<String> CLAN_COMMANDS = Set.of("create_clan", "increase_clan_level", "learn_clan_skills", "change_clan_leader", "cancel_clan_leader_change", "dissolve_clan", "recover_clan", "create_ally",
		"dissolve_ally", "create_academy", "create_royal", "create_knight", "rename_pledge", "assign_subpl_leader");

	// Buff sets of the buffer page, as skill id and level. Levels are the highest ones the client knows. They must fit MaxBuffAmount and MaxDanceAmount.
	// Every skill must also be in CommunityAvailableBuffs of CommunityBoard.ini.
	private static final Map<String, int[][]> BUFF_SETS = Map.of(
		"knight", new int[][] {
			// Wind Walk, Haste, Might, Berserker Spirit, Vampiric Rage, Blessed Body, Shield, Magic Barrier, Greater Shield, Chant of Victory
			{ 1204, 2 }, { 1086, 2 }, { 1068, 3 }, { 1062, 2 }, { 1268, 4 }, { 1045, 6 }, { 1040, 3 }, { 1036, 2 }, { 1389, 3 }, { 1363, 1 },
			// Advanced Block, Blessed Shield, Mental Shield, Elemental, Arcane and Divine Protection, Unholy and Holy Resistance
			{ 1304, 3 }, { 1243, 6 }, { 1035, 4 }, { 1352, 1 }, { 1354, 1 }, { 1353, 1 }, { 1393, 3 }, { 1392, 3 },
			// Songs of Wind, Earth, Warding, Vitality, Renewal and Champion
			{ 268, 1 }, { 264, 1 }, { 267, 1 }, { 304, 1 }, { 349, 1 }, { 364, 1 },
			// Dances of Warrior, Fury, Vampire, Aqua Guard and Earth Guard, Song of Storm Guard
			{ 271, 1 }, { 275, 1 }, { 310, 1 }, { 307, 1 }, { 309, 1 }, { 308, 1 }
		},
		"warrior", new int[][] {
			// Wind Walk, Haste, Might, Focus, Berserker Spirit, Death Whisper, Vampiric Rage, Blessed Body, Shield, Magic Barrier, Greater Might, Chant of Victory
			{ 1204, 2 }, { 1086, 2 }, { 1068, 3 }, { 1077, 3 }, { 1062, 2 }, { 1242, 3 }, { 1268, 4 }, { 1045, 6 }, { 1040, 3 }, { 1036, 2 }, { 1388, 3 }, { 1363, 1 },
			// Elemental, Arcane and Divine Protection, Blessing of Queen, Unholy and Holy Resistance
			{ 1352, 1 }, { 1354, 1 }, { 1353, 1 }, { 4699, 13 }, { 1393, 3 }, { 1392, 3 },
			// Songs of Wind, Earth, Warding, Vitality, Renewal and Champion
			{ 268, 1 }, { 264, 1 }, { 267, 1 }, { 304, 1 }, { 349, 1 }, { 364, 1 },
			// Dances of Warrior, Fury, Vampire, Fire and Aqua Guard, Song of Hunter
			{ 271, 1 }, { 275, 1 }, { 310, 1 }, { 274, 1 }, { 307, 1 }, { 269, 1 }
		},
		"wizard", new int[][] {
			// Wind Walk, Acumen, Empower, Wild Magic, Berserker Spirit, Mental Shield, Concentration, Clarity, Blessed Body, Shield, Magic Barrier, Greater Shield
			{ 1204, 2 }, { 1085, 3 }, { 1059, 3 }, { 1303, 2 }, { 1062, 2 }, { 1035, 4 }, { 1078, 6 }, { 1397, 3 }, { 1045, 6 }, { 1040, 3 }, { 1036, 2 }, { 1389, 3 },
			// Chant of Magnus, Elemental, Arcane and Divine Protection, Gift of Seraphim, Unholy and Holy Resistance
			{ 1413, 1 }, { 1352, 1 }, { 1354, 1 }, { 1353, 1 }, { 4703, 13 }, { 1393, 3 }, { 1392, 3 },
			// Songs of Wind, Earth, Warding, Vitality, Renewal and Meditation
			{ 268, 1 }, { 264, 1 }, { 267, 1 }, { 304, 1 }, { 349, 1 }, { 363, 1 },
			// Dances of Mystic, Siren, Concentration and Aqua Guard, Songs of Storm Guard and Invocation
			{ 273, 1 }, { 365, 1 }, { 276, 1 }, { 307, 1 }, { 308, 1 }, { 270, 1 }
		});

	private static final BiPredicate<String, Player> COMBAT_CHECK = (command, player) -> {
		boolean commandCheck = false;
		for (final String c : CUSTOM_COMMANDS) {
			if (c != null && command.startsWith(c)) {
				commandCheck = true;
				break;
			}
		}
		return commandCheck && (player.isCastingNow() || player.isInCombat() || player.isInDuel() || player.isInOlympiadMode() || player.isInsideZone(ZoneId.SIEGE) || player.isInsideZone(ZoneId.PVP)
			|| player.getPvpFlag() > 0 || player.isAlikeDead() || player.isOnEvent() || player.isInStoreMode());
	};

	/** Players with karma may use everything on the board except buffs and heals (CommunityKarmaDisabled). */
	private static final BiPredicate<String, Player> KARMA_CHECK = (command, player) -> Config.COMMUNITYBOARD_KARMA_DISABLED && (player.getReputation() < 0)
		&& (command.startsWith("_bbsbuff") || command.startsWith("_bbsheal") || command.startsWith("_bbstop;buffer/"));

	public @Override final String[] getCommunityBoardCommands() {
		final List<String> commands = new ArrayList<>();
		commands.addAll(Arrays.asList(COMMANDS));
		commands.addAll(Arrays.asList(CUSTOM_COMMANDS));
		return commands.stream().filter(Objects::nonNull).toArray(String[]::new);
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		if (command.startsWith("_bbsteleport") || command.startsWith("_bbstop;gatekeeper/")) {
			final String refusal = getGatekeeperRefusal(player);
			if (refusal != null) {
				player.sendMessage(refusal);
				return false;
			}
		}

		if ((command.startsWith("_bbsservice") || command.startsWith("_bbstop;services/")) && !player.isInsideZone(ZoneId.PEACE)) {
			player.sendMessage("Services can only be used in a peaceful zone.");
			return false;
		}

		// Old custom conditions check move to here
		if ((Config.COMMUNITYBOARD_COMBAT_DISABLED || SERVICE_COMMANDS.stream().anyMatch(command::startsWith)) && COMBAT_CHECK.test(command, player)) {
			player.sendMessage("You can't use the Community Board right now.");
			return false;
		}

		if (KARMA_CHECK.test(command, player)) {
			player.sendMessage("Players with karma cannot use the buffer.");
			return false;
		}

		if (Config.COMMUNITYBOARD_PEACE_ONLY && !player.isInsideZone(ZoneId.PEACE)) {
			player.sendMessage("Community Board cannot be used out of peace zone.");
			return false;
		}

		if ("_bbsmenu".equals(command)) {
			if (!OPEN_MENUS.remove(player)) {
				OPEN_MENUS.add(player);
			}
			return parseCommunityBoardCommand(LAST_PAGES.getOrDefault(player, "_bbshome"), player);
		}
		LAST_PAGES.put(player, getPageCommand(command));

		String returnHtml = null;
		final String customPath = Config.CUSTOM_CB_ENABLED ? "Custom/" : "";

		if ("_bbshome".equals(command) || "_bbstop".equals(command) || "_bbstop;home.html".equals(command)) {
			CommunityBoardHandler.getInstance().addBypass(player, "Home", command);
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "home.html");
			if (returnHtml == null) {
				returnHtml = "<html><body><br><br><center>Missing: data/html/CommunityBoard/" + customPath + "home.html</center><br><br></body></html>";
			}
			else {
				if (!Config.CUSTOM_CB_ENABLED) {
					returnHtml = returnHtml.replace("%clan_count%", Integer.toString(ClanTable.getInstance().getClanCount()));
				}
				returnHtml = applyHomeReplacements(returnHtml, player);
			}
		}
		else if ("_bbsvoucher".equals(command)) {
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "voucher.html");
		}
		else if ("_bbsvote".equals(command)) {
			if (!Config.CUSTOM_VOTE_ENABLE) {
				player.sendMessage("The vote reward system is currently disabled.");
			}
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "vote.html");
			returnHtml = applyVoteReplacements(returnHtml, player);
		}
		else if ("_bbsvoteclaim".equals(command)) {
			if (!Config.CUSTOM_VOTE_ENABLE) {
				player.sendMessage("The vote reward system is currently disabled.");
			}
			else {
				VoteManager.getInatance().getReward(player, VoteSite.HOPZONE.ordinal());
			}
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "vote.html");
			returnHtml = applyVoteReplacements(returnHtml, player);
		}
		else if ("_bbsevent".equals(command)) {
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "events/auto.html");
		}
		else if (command.startsWith("_bbseventreg;")) {
			final String remainder = command.substring("_bbseventreg;".length()).trim();
			final String[] segments = remainder.split(";");
			final String questName = segments[0];
			if (!questName.isEmpty()) {
				final Quest quest = QuestManager.getInstance().getQuest(questName);
				if (quest instanceof Event event) {
					if ((segments.length >= 2) && "leave".equalsIgnoreCase(segments[1].trim())) {
						event.tryLeaveEventRegistration(player);
					}
					else {
						event.eventBypass(player, "Participate");
					}
				}
			}
			returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + "events/auto.html");
		}
		else {
			if (command.startsWith("_bbstop;")) {
				CommunityBoardHandler.getInstance().addBypass(player, "Home", command);
				final String path = command.replace("_bbstop;", "");
				if (path.length() > 0 && path.endsWith(".html") && !path.contains(".."))
					returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/" + customPath + path);
				if ("vote.html".equalsIgnoreCase(path)) {
					returnHtml = applyVoteReplacements(returnHtml, player);
				}
				else if ("premium/main.html".equalsIgnoreCase(path) && !isPremiumSold()) {
					returnHtml = HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "premium/info.html");
				}
			}
			else if (command.startsWith("_bbsmultisell")) {
				final String fullBypass = command.replace("_bbsmultisell;", "");
				final String[] buypassOptions = fullBypass.split(",");
				final int multisellId = Integer.parseInt(buypassOptions[0]);
				final String page = buypassOptions[1];
				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
				if (isBoardMultisell(multisellId)) {
					MultisellData.getInstance().separateAndSend(multisellId, player, null, false);
				}
			}
			else if (command.startsWith("_bbsexcmultisell")) {
				final String fullBypass = command.replace("_bbsexcmultisell;", "");
				final String[] buypassOptions = fullBypass.split(",");
				final int multisellId = Integer.parseInt(buypassOptions[0]);
				final String page = buypassOptions[1];
				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
				if (isBoardMultisell(multisellId)) {
					MultisellData.getInstance().separateAndSend(multisellId, player, null, true);
				}
			}
			else if (command.startsWith("_bbssell")) {
				final String page = command.replace("_bbssell;", "");
				returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/" + page + ".html");
				player.sendPacket(new BuyList(new ProductList(SELL_LIST), player, 0)); // Nothing to buy here.
				player.sendPacket(new ExBuySellList(player, false));
			}
			else if (command.startsWith("_bbsservice;")) {
				returnHtml = useService(player, command.substring("_bbsservice;".length()).trim());
			}
			else if (command.startsWith("_bbsteleport;")) {
				teleport(player, command.substring("_bbsteleport;".length()).trim());
				return false;
			}
			else if (command.startsWith("_bbsbuff;")) {
				final String[] options = command.substring("_bbsbuff;".length()).split(";");
				buff(player, options[0]);
				returnHtml = HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "buffer/main.html");
			}
			else if (command.startsWith("_bbsheal")) {
				heal(player);
				returnHtml = HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "buffer/main.html");
			}
			else if (command.equals("_bbsdelevel")) {
				if (player.getInventory().getInventoryItemCount(Config.COMMUNITYBOARD_CURRENCY, -1) < Config.COMMUNITYBOARD_DELEVEL_PRICE) {
					player.sendMessage("Not enough currency!");
				}
				else if (player.getLevel() == 1) {
					player.sendMessage("You are at minimum level!");
				}
				else {
					player.destroyItemByItemId("CB_Delevel", Config.COMMUNITYBOARD_CURRENCY, Config.COMMUNITYBOARD_DELEVEL_PRICE, player, true);
					final int newLevel = player.getLevel() - 1;
					player.setExp(ExperienceData.getInstance().getExpForLevel(newLevel));
					player.getStat().setLevel((byte) newLevel);
					player.setCurrentHpMp(player.getMaxHp(), player.getMaxMp());
					player.setCurrentCp(player.getMaxCp());
					player.broadcastUserInfo();
					player.checkPlayerSkills(); // Adjust skills according to new level.
					returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/delevel/complete.html");
				}
			}
			else if (command.startsWith("_bbspremium")) {
				final String fullBypass = command.replace("_bbspremium;", "");
				final String[] buypassOptions = fullBypass.split(",");
				final int premiumDays = Integer.parseInt(buypassOptions[0]);
				if (premiumDays < 1 || premiumDays > 30 || player.getInventory().getInventoryItemCount(Config.COMMUNITY_PREMIUM_COIN_ID, -1) < (long) Config.COMMUNITY_PREMIUM_PRICE_PER_DAY * premiumDays) {
					player.sendMessage("Not enough currency!");
				}
				else {
					player.destroyItemByItemId("CB_Premium", Config.COMMUNITY_PREMIUM_COIN_ID, (long) Config.COMMUNITY_PREMIUM_PRICE_PER_DAY * premiumDays, player, true);
					PremiumManager.getInstance().addPremiumTime(player.getAccountName(), premiumDays, TimeUnit.DAYS);
					player.sendMessage("Your account will now have premium status until " + new SimpleDateFormat("dd.MM.yyyy HH:mm").format(PremiumManager.getInstance().getPremiumExpiration(player.getAccountName()))
						+ ".");
					if (Config.PC_CAFE_RETAIL_LIKE) {
						PcCafePointsManager.getInstance().run(player);
					}
					returnHtml = HtmCache.getInstance().getHtm(player, "data/html/CommunityBoard/Custom/premium/thankyou.html");
				}
			}
		}

		if (returnHtml != null) {
			CommunityBoardHandler.separateAndSend(applyPageReplacements(returnHtml, player), player);
		}
		return false;
	}

	private static final boolean isPremiumSold() {
		return Config.PREMIUM_SYSTEM_ENABLED && Config.COMMUNITY_PREMIUM_SYSTEM_ENABLED;
	}

	/** Fills in what every page may hold: the menu on the left, the prices and the VIP time. */
	private static final String applyPageReplacements(final String html, final Player player) {
		String result = html;
		if (result.contains("%navigation%")) {
			final String navigation = HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "navigation.html");
			result = result.replace("%navigation%", navigation == null ? "" : hideDisabledServices(navigation));
			final String list = OPEN_MENUS.contains(player) ? HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "navigation_list.html") : null;
			result = result.replace("%menu_list%", list == null ? "" : list);
		}
		if (result.contains("_price%")) {
			result = result.replace("%delevel_price%", String.format(Locale.ENGLISH, "%,d", Config.COMMUNITYBOARD_DELEVEL_PRICE)).replace("%currency%", getItemName(Config.COMMUNITYBOARD_CURRENCY));
			result = result.replace("%premium_price%", String.format(Locale.ENGLISH, "%,d", Config.COMMUNITY_PREMIUM_PRICE_PER_DAY)).replace("%premium_currency%", getItemName(Config.COMMUNITY_PREMIUM_COIN_ID));
		}
		return result.contains("%vip_expire%") ? applyHomeReplacements(result, player) : result;
	}

	/** Takes the menu rows of services that are switched off in CommunityBoard.ini out of the menu. */
	private static final String hideDisabledServices(final String navigation) {
		String result = navigation;
		if (!Config.COMMUNITYBOARD_ENABLE_MULTISELLS) {
			result = hideRow(result, "merchant/main.html");
		}
		if (!Config.COMMUNITYBOARD_ENABLE_TELEPORTS) {
			result = hideRow(result, "gatekeeper/main.html");
		}
		return result;
	}

	private static final String hideRow(final String html, final String page) {
		final int link = html.indexOf(page);
		final int start = html.lastIndexOf("<tr>", link);
		final int end = html.indexOf("</tr>", link);
		return (link < 0) || (start < 0) || (end < 0) ? html : html.substring(0, start) + html.substring(end + "</tr>".length());
	}

	private static final String getItemName(final int itemId) {
		final ItemTemplate template = ItemData.getInstance().getTemplate(itemId);
		return template == null ? "Item " + itemId : template.getName();
	}

	private static final boolean pay(final Player player, final String process, final long price) {
		if (price < 1) {
			return true;
		}
		if (player.getInventory().getInventoryItemCount(Config.COMMUNITYBOARD_CURRENCY, -1) < price) {
			player.sendMessage("Not enough currency!");
			return false;
		}
		return player.destroyItemByItemId(process, Config.COMMUNITYBOARD_CURRENCY, price, player, true);
	}

	/** Board commands are not checked against the page the player has open, so only the board's own shop lists may be opened with them. */
	private static boolean isBoardMultisell(int multisellId) {
		return multisellId >= 600000 && multisellId <= 600099;
	}

	/** @return the command that shows the page of the given command again, without doing its action a second time */
	private static final String getPageCommand(final String command) {
		if (command.startsWith("_bbstop") || command.startsWith("_bbsvote")) {
			return "_bbsvoteclaim".equals(command) ? "_bbsvote" : command;
		}
		if (command.startsWith("_bbsmultisell;") || command.startsWith("_bbsexcmultisell;")) {
			final int comma = command.indexOf(',');
			return comma < 0 ? "_bbshome" : "_bbstop;" + command.substring(comma + 1) + ".html";
		}
		if (command.startsWith("_bbssell;")) {
			return "_bbstop;" + command.substring("_bbssell;".length()) + ".html";
		}
		if (command.startsWith("_bbsservice;")) {
			final String service = command.substring("_bbsservice;".length()).trim();
			if (service.startsWith("sub")) {
				return "_bbsservice;" + (service.equals("subadd") || service.equals("subswitch") || service.equals("subdelete") ? service : "sub");
			}
			return service.equals("class") || service.startsWith("setclass;") ? "_bbsservice;class" : service.startsWith("clan;") ? "_bbstop;services/clan.html" : "_bbstop;services/main.html";
		}
		return "_bbshome";
	}

	/** @return true if the player may use the services that NPCs normally give */
	private static final boolean canUseServices(final Player player) {
		return player.isInsideZone(ZoneId.PEACE) && !(COMBAT_CHECK.test("_bbsservice", player) || player.isJailed() || player.hasItemRequest() || player.isProcessingTransaction() || (player.getActiveTradeList() != null));
	}

	/**
	 * The warehouse and clan packets only work with the NPC the player talked to last. These two stand nowhere in the world, they
	 * answer from the board. Every later packet asks canInteract again, so they refuse in combat, in the Olympiad and so on.
	 */
	private static final class Keepers {
		static final Warehouse WAREHOUSE = new Warehouse(NpcData.getInstance().getTemplate(30005)) { // Warehouse Keeper Wilford
			@Override
			public boolean canInteract(final Player player) {
				return canUseServices(player);
			}
		};
		static final VillageMaster CLAN = new VillageMaster(NpcData.getInstance().getTemplate(30026)) { // Grand Master Bitz
			@Override
			public boolean canInteract(final Player player) {
				return canUseServices(player);
			}
		};
	}

	/** Board commands are not checked against the open page, so everything the player sends is checked here or in the called function. */
	private static final String useService(final Player player, final String service) {
		String page = "services/main.html";
		if (!canUseServices(player)) {
			player.sendMessage("You can't use the services right now.");
		}
		else if (service.startsWith("clan;")) {
			page = "services/clan.html";
			useClanService(player, service.substring("clan;".length()).trim());
		}
		else if (service.startsWith("setclass;")) {
			changeClass(player, service.substring("setclass;".length()).trim());
			return getClassPage(player);
		}
		else if (service.startsWith("sub")) {
			return useSubclassService(player, service.split(";"));
		}
		else {
			switch (service) {
				case "depositp", "withdrawp", "depositc", "withdrawc" -> {
					final IBypassHandler handler = BypassHandler.getInstance().getHandler(service);
					if (handler != null) {
						player.setLastFolkNPC(Keepers.WAREHOUSE);
						handler.useBypass(service, player, Keepers.WAREHOUSE);
					}
				}
				case "dyedraw" -> player.sendPacket(new HennaEquipList(player));
				case "dyeremove" -> player.sendPacket(new HennaRemoveList(player));
				case "augment" -> player.sendPacket(ExShowVariationMakeWindow.STATIC_PACKET);
				case "unaugment" -> player.sendPacket(ExShowVariationCancelWindow.STATIC_PACKET);
				case "class" -> {
					return getClassPage(player);
				}
			}
		}
		return HtmCache.getInstance().getHtm(player, CUSTOM_PATH + page);
	}

	private static final void useClanService(final Player player, final String command) {
		final String name = command.split(" ")[0];
		if (!CLAN_COMMANDS.contains(name)) {
			return;
		}
		if (!name.equals("create_clan") && !player.isClanLeader()) {
			player.sendMessage("Only a clan leader can do this.");
			return;
		}
		player.setLastFolkNPC(Keepers.CLAN);
		Keepers.CLAN.onBypassFeedback(player, command);
	}

	/** @return the classes the player can take now: the next step of the own class only */
	private static final List<ClassId> getNextClasses(final Player player) {
		final ClassId current = player.getClassId();
		final int minLevel = current.level() == 0 ? 20 : current.level() == 1 ? 40 : Integer.MAX_VALUE; // The third class comes from its quest.
		return player.getLevel() < minLevel ? List.of() : Arrays.stream(ClassId.values()).filter(c -> c.getParent() == current).toList();
	}

	private static final String getClassPage(final Player player) {
		final String html = HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "services/class.html");
		if (html == null) {
			return null;
		}
		final int step = player.getClassId().level();
		final List<ClassId> classes = getNextClasses(player);
		final String text = !classes.isEmpty() ? "Choose carefully, the change can't be undone." : step == 0 ? "The first class change needs level 20." : step == 1 ? "The second class change needs level 40."
			: step == 2 ? "The third class change is made through its quest, from level 76." : "You have already finished every class change.";
		final StringBuilder list = new StringBuilder();
		for (final ClassId next : classes) {
			list.append("<tr><td align=center><button value=\"").append(ClassListData.getInstance().getClass(next).getClassName()).append("\" action=\"bypass _bbsservice;setclass;").append(next.getId())
				.append("\" width=165 height=27 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\"></td></tr>");
		}
		if (classes.isEmpty()) {
			list.append("<tr><td height=10></td></tr>");
		}
		return html.replace("%class_text%", "Your class: <font color=\"LEVEL\">" + ClassListData.getInstance().getClass(player.getClassId()).getClassName() + "</font><br1>" + text).replace("%class_list%", list.toString());
	}

	private static final void changeClass(final Player player, final String id) {
		final Quest classMaster = QuestManager.getInstance().getQuest("ClassMaster");
		if ((classMaster == null) || getNextClasses(player).stream().noneMatch(c -> Integer.toString(c.getId()).equals(id))) {
			return;
		}
		if (player.isTransformed() || player.isSubclassLocked() || player.isMounted()) {
			player.sendMessage("You cannot change class right now.");
			return;
		}
		classMaster.showResult(player, classMaster.onEvent("setclass " + id, null, player)); // Costs and rewards are in config/ClassMaster.xml.
	}

	/** Everything a subclass owns in the database, as table, character column and class index column. */
	private static final String[][] SUBCLASS_TABLES = {
		{ "character_hennas", "charId", "class_index" }, { "character_shortcuts", "charId", "class_index" }, { "character_skills_save", "charId", "class_index" }, { "character_skills", "charId", "class_index" },
		{ "character_recipebook", "charId", "classIndex" }, { "character_summon_skills_save", "ownerId", "ownerClassIndex" }, { "character_subclasses", "charId", "class_index" }
	};

	/** The Change Class page: sub, subadd[;class], subswitch[;index], subdelete[;index;class[;yes]]. The rules are those of the village masters. */
	private static final String useSubclassService(final Player player, final String[] args) {
		final int first = getNumber(args, 1);
		final int second = getNumber(args, 2);
		switch (args[0]) {
			case "subadd" -> {
				if (args.length > 1) {
					addSubclass(player, first);
					return getSubclassPage(player, "");
				}
				final String refusal = getAddRefusal(player);
				final List<String> buttons = new ArrayList<>();
				if (refusal == null) {
					for (final ClassId id : getAvailableSubclasses(player)) {
						buttons.add(getServiceButton(getClassName(id.getId()), "subadd;" + id.getId(), 165));
					}
				}
				return getSubclassPage(player, "Add Subclass", refusal != null ? refusal : buttons.isEmpty() ? "There is no class you can add." : "Choose your new subclass. It starts at level " + Config.BASE_SUBCLASS_LEVEL + ".", buttons, 3, "sub");
			}
			case "subswitch" -> {
				if (args.length > 1) {
					switchClass(player, first);
					return getSubclassPage(player, "");
				}
				final List<String> buttons = new ArrayList<>();
				if (player.getClassIndex() != 0) {
					buttons.add(getServiceButton(getClassName(player.getBaseClass()) + " (Main)", "subswitch;0", 220));
				}
				for (final SubClassHolder sub : getSubclasses(player)) {
					if (sub.getClassIndex() != player.getClassIndex()) {
						buttons.add(getServiceButton(getClassName(sub.getClassId()) + " (" + sub.getLevel() + ")", "subswitch;" + sub.getClassIndex(), 220));
					}
				}
				return getSubclassPage(player, "Switch Class", buttons.isEmpty() ? "You have no subclass yet." : "Choose the class you want to play now.", buttons, 1, "sub");
			}
			case "subdelete" -> {
				final SubClassHolder chosen = args.length > 2 ? player.getSubClasses().get(first) : null;
				if ((chosen != null) && (chosen.getClassId() == second)) {
					if ((args.length > 3) && args[3].equals("yes")) {
						deleteSubclass(player, chosen);
						return getSubclassPage(player, "");
					}
					return getSubclassPage(player, "Delete Subclass", "Delete <font color=\"LEVEL\">" + getClassName(second) + "</font>, level " + chosen.getLevel() + "?<br1><font color=\"FF6666\">Its level, skills and dyes are lost for good.</font>",
						List.of(getServiceButton("Yes, delete it", "subdelete;" + first + ";" + second + ";yes", 220)), 1, "subdelete");
				}
				final List<String> buttons = new ArrayList<>();
				for (final SubClassHolder sub : getSubclasses(player)) {
					buttons.add(getServiceButton(getClassName(sub.getClassId()) + " (" + sub.getLevel() + ")", "subdelete;" + sub.getClassIndex() + ";" + sub.getClassId(), 220));
				}
				return getSubclassPage(player, "Delete Subclass", buttons.isEmpty() ? "You have no subclass yet." : "Choose the subclass to delete. You will be asked once more.", buttons, 1, "sub");
			}
		}
		return getSubclassPage(player, "");
	}

	private static final int getNumber(final String[] args, final int index) {
		return (args.length > index) && args[index].matches("\\d{1,4}") ? Integer.parseInt(args[index]) : -1;
	}

	private static final String getClassName(final int classId) {
		return ClassListData.getInstance().getClass(classId).getClassName();
	}

	private static final String getServiceButton(final String name, final String service, final int width) {
		return "<button value=\"" + name + "\" action=\"bypass _bbsservice;" + service + "\" width=" + width + " height=" + (width < 200 ? 24 : 27) + " back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\">";
	}

	private static final List<SubClassHolder> getSubclasses(final Player player) {
		return player.getSubClasses().values().stream().sorted(Comparator.comparingInt(SubClassHolder::getClassIndex)).toList();
	}

	/** The first page of Change Class. */
	private static final String getSubclassPage(final Player player, final String text) {
		final StringBuilder info = new StringBuilder("Main class: <font color=\"LEVEL\">").append(getClassName(player.getBaseClass())).append("</font>");
		for (final SubClassHolder sub : getSubclasses(player)) {
			info.append("<br1>Subclass ").append(sub.getClassIndex()).append(": <font color=\"LEVEL\">").append(getClassName(sub.getClassId())).append("</font>, level ").append(sub.getLevel());
		}
		return getSubclassPage(player, "Change Class", info + text,
			List.of(getServiceButton("Add Subclass", "subadd", 220), getServiceButton("Switch Class", "subswitch", 220), getServiceButton("Delete Subclass", "subdelete", 220)), 1, null);
	}

	private static final String getSubclassPage(final Player player, final String title, final String text, final List<String> buttons, final int columns, final String back) {
		final String html = HtmCache.getInstance().getHtm(player, CUSTOM_PATH + "services/subclass.html");
		if (html == null) {
			return null;
		}
		final StringBuilder list = new StringBuilder();
		for (int i = 0; i < buttons.size(); i++) {
			list.append(i % columns == 0 ? "<tr>" : "").append("<td align=center>").append(buttons.get(i)).append("</td>").append((i % columns == columns - 1) || (i == buttons.size() - 1) ? "</tr>" : "");
		}
		if (buttons.isEmpty()) {
			list.append("<tr><td height=10></td></tr>");
		}
		final String logo = buttons.size() > 12 ? "" : "<tr><td align=center><img src=\"L2Sypher.EmblemSmall\" width=105 height=108></td></tr>"; // The long class list needs the space.
		return html.replace("%sub_logo%", logo).replace("%sub_title%", title).replace("%sub_text%", "You play now: <font color=\"LEVEL\">" + getClassName(player.getClassId().getId()) + "</font><br1>" + text).replace("%sub_list%", list.toString())
			.replace("%sub_back%", back == null ? "_bbstop;services/main.html" : "_bbsservice;" + back);
	}

	/** @return the classes the player may add, by the rules of the village masters, without Kamael and other later races */
	private static final List<ClassId> getAvailableSubclasses(final Player player) {
		final ClassId base = ClassId.getClassId(player.getBaseClass());
		final Set<ClassId> classes = Keepers.CLAN.getSubclasses(player, base.level() > 2 ? base.getParent().getId() : base.getId());
		return classes == null ? List.of() : classes.stream().filter(c -> switch (c.getRace()) {
			case HUMAN, ELF, DARK_ELF, ORC, DWARF -> true;
			default -> false;
		}).filter(c -> player.getSubClasses().values().stream().noneMatch(sub -> ClassId.getClassId(sub.getClassId()).equalsOrChildOf(c))).toList();
	}

	private static final boolean hasFinished(final Player player, final String quest) {
		final QuestState state = player.getQuestState(quest);
		return (state != null) && state.isCompleted();
	}

	/** @return why the player may not add a subclass now, or null */
	private static final String getAddRefusal(final Player player) {
		if (player.getTotalSubClasses() >= Config.MAX_SUBCLASS) {
			return "You already have " + Config.MAX_SUBCLASS + " subclasses.";
		}
		if ((player.getLevel() < 75) || player.getSubClasses().values().stream().anyMatch(sub -> sub.getLevel() < 75)) {
			return "Your class and all your subclasses must be level 75 or higher.";
		}
		if (!Config.ALT_GAME_SUBCLASS_WITHOUT_QUESTS && !player.isNoble() && !(hasFinished(player, "Q00234_FatesWhisper") && hasFinished(player, "Q00235_MimirsElixir"))) {
			return "First finish the quests Fate's Whisper and Mimir's Elixir.";
		}
		return null;
	}

	/** Checks what every subclass change needs, and tells the player what is wrong. */
	private static final boolean canChangeSubclass(final Player player) {
		String refusal = null;
		if (player.isCastingNow() || player.isAllSkillsDisabled()) {
			refusal = "You can't do this while you use a skill.";
		}
		else if (player.isTransformed() || player.isMounted() || player.isSubclassLocked()) {
			refusal = "You can't do this right now.";
		}
		else if (player.hasSummon()) {
			refusal = "Send your summon or pet away first.";
		}
		else if (!player.isInventoryUnder90(true) || (player.getWeightPenalty() >= 2)) {
			refusal = "Your inventory is too full or too heavy.";
		}
		else if (!player.getClient().getFloodProtectors().canChangeSubclass()) {
			refusal = "Wait a moment and try again.";
		}
		if (refusal != null) {
			player.sendMessage(refusal);
		}
		return refusal == null;
	}

	private static final void addSubclass(final Player player, final int classId) {
		if ((getAddRefusal(player) != null) || getAvailableSubclasses(player).stream().noneMatch(c -> c.getId() == classId) || !canChangeSubclass(player)) {
			return;
		}
		final int index = player.getTotalSubClasses() + 1;
		if (player.addSubClass(classId, index, false)) {
			player.setActiveClass(index);
			player.sendMessage("You are now " + getClassName(classId) + ".");
			player.broadcastUserInfo();
		}
	}

	private static final void switchClass(final Player player, final int index) {
		if ((index == player.getClassIndex()) || ((index != 0) && !player.getSubClasses().containsKey(index)) || !canChangeSubclass(player)) {
			return;
		}
		player.setActiveClass(index);
		player.sendMessage("You are now " + getClassName(player.getClassId().getId()) + ".");
		player.broadcastUserInfo();
	}

	/** Deletes a subclass. The later ones move one place down, because new subclasses always take the place after the last one. */
	private static final void deleteSubclass(final Player player, final SubClassHolder subclass) {
		if (!canChangeSubclass(player)) {
			return;
		}
		if (player.getClassIndex() != 0) {
			player.setActiveClass(0); // Saves the played class, so the database is up to date.
			if (player.getClassIndex() != 0) {
				return;
			}
		}
		final int index = subclass.getClassIndex();
		final List<SubClassHolder> later = getSubclasses(player).stream().filter(sub -> sub.getClassIndex() > index).toList();
		try (Connection con = DatabaseFactory.getConnection()) {
			con.setAutoCommit(false);
			try {
				for (final String[] table : SUBCLASS_TABLES) {
					try (PreparedStatement delete = con.prepareStatement("DELETE FROM " + table[0] + " WHERE " + table[1] + "=? AND " + table[2] + "=?")) {
						delete.setInt(1, player.getObjectId());
						delete.setInt(2, index);
						delete.executeUpdate();
					}
					for (final SubClassHolder sub : later) {
						try (PreparedStatement move = con.prepareStatement("UPDATE " + table[0] + " SET " + table[2] + "=? WHERE " + table[1] + "=? AND " + table[2] + "=?")) {
							move.setInt(1, sub.getClassIndex() - 1);
							move.setInt(2, player.getObjectId());
							move.setInt(3, sub.getClassIndex());
							move.executeUpdate();
						}
					}
				}
				con.commit();
			}
			catch (Exception e) {
				con.rollback();
				throw e;
			}
			finally {
				con.setAutoCommit(true);
			}
		}
		catch (Exception e) {
			LOGGER.log(Level.WARNING, "Could not delete subclass " + index + " of " + player, e);
			player.sendMessage("The subclass could not be deleted.");
			return;
		}
		player.getSubClasses().remove(index);
		for (final SubClassHolder sub : later) {
			player.getSubClasses().remove(sub.getClassIndex());
			sub.setClassIndex(sub.getClassIndex() - 1);
			player.getSubClasses().put(sub.getClassIndex(), sub);
		}
		player.sendMessage(getClassName(subclass.getClassId()) + " was deleted.");
		player.broadcastUserInfo();
	}

	/** @return why the player may not use the gatekeeper pages and their teleports now, or null */
	private static final String getGatekeeperRefusal(final Player player) {
		if (player.isInOlympiadMode()) {
			return "You can't use the Gatekeeper in the Olympiad.";
		}
		if (player.isInSiege() || player.isInsideZone(ZoneId.SIEGE)) {
			return "You can't use the Gatekeeper during a siege.";
		}
		if (player.getPvpFlag() > 0) {
			return "You can't use the Gatekeeper while you are flagged.";
		}
		if (player.isInCombat() || player.isInDuel()) {
			return "You can't use the Gatekeeper while you are fighting.";
		}
		return null;
	}

	private static final void teleport(final Player player, final String name) {
		final Location location = Config.COMMUNITY_AVAILABLE_TELEPORTS.get(name);
		if (location == null) {
			player.sendMessage("This destination is not available.");
			return;
		}
		if (player.isJailed() || player.cannotEscape() || player.isCombatFlagEquipped()) {
			player.sendMessage("You can't teleport right now.");
			return;
		}
		if (!Config.TELEPORT_WHILE_SIEGE_IN_PROGRESS) {
			final Siege siege = SiegeManager.getInstance().getSiege(location);
			if ((siege != null) && siege.isInProgress()) {
				player.sendMessage("You can't teleport to a castle that is under siege.");
				return;
			}
		}
		if (pay(player, "CB_Teleport", Config.COMMUNITYBOARD_TELEPORT_PRICE)) {
			player.sendPacket(new ShowBoard()); // Closes the board.
			player.teleToLocation(location, null);
		}
	}

	/** Buffs and heals work in peaceful zones only. */
	private static final boolean isInTown(final Player player) {
		if (player.isInsideZone(ZoneId.PEACE)) {
			return true;
		}
		player.sendMessage("This works only in towns and other peaceful zones.");
		return false;
	}

	private static final List<Creature> getTargets(final Player player) {
		final List<Creature> targets = new ArrayList<>(4);
		targets.add(player);
		final Pet pet = player.getPet();
		if (pet != null) {
			targets.add(pet);
		}
		targets.addAll(player.getServitors().values());
		targets.removeIf(Creature::isDead);
		return targets;
	}

	private static final void buff(final Player player, final String setName) {
		final int[][] buffSet = BUFF_SETS.get(setName);
		if ((buffSet == null) || !isInTown(player)) {
			return;
		}
		final List<Skill> skills = new ArrayList<>(buffSet.length);
		for (final int[] buff : buffSet) {
			final Skill skill = Config.COMMUNITY_AVAILABLE_BUFFS.contains(buff[0]) ? SkillData.getInstance().getSkill(buff[0], buff[1]) : null;
			if (skill != null) {
				skills.add(skill);
			}
		}
		if (!pay(player, "CB_Buff", (long) Config.COMMUNITYBOARD_BUFF_PRICE * skills.size())) {
			return;
		}
		for (final Creature target : getTargets(player)) {
			for (final Skill skill : skills) {
				if (target.isPlayer() || skill.isSharedWithSummon()) {
					skill.applyEffects(player, target, false, false, true, BUFF_SECONDS, null);
					if (Config.COMMUNITYBOARD_CAST_ANIMATIONS) {
						player.sendPacket(new MagicSkillUse(player, target, skill.getId(), skill.getLevel(), skill.getHitTime(), skill.getReuseDelay()));
					}
				}
			}
		}
	}

	private static final void heal(final Player player) {
		if (!isInTown(player) || !pay(player, "CB_Heal", Config.COMMUNITYBOARD_HEAL_PRICE)) {
			return;
		}
		for (final Creature target : getTargets(player)) {
			target.setCurrentHpMp(target.getMaxHp(), target.getMaxMp());
			target.setCurrentCp(target.getMaxCp());
		}
	}

	private static final String applyHomeReplacements(final String html, final Player player) {
		if (html == null) {
			return null;
		}
		final SimpleDateFormat serverTimeFormat = new SimpleDateFormat("HH:mm dd.MM.yyyy");
		final String serverTime = serverTimeFormat.format(new Date());

		final GameTimeTaskManager gameTime = GameTimeTaskManager.getInstance();
		final String gameTimeText = String.format("%02d:%02d", gameTime.getGameHour(), gameTime.getGameMinute());

		String vipExpireText = "-";
		if (Config.VIP_SYSTEM_ENABLED && (player.getVipTier() > 0)) {
			final long expiration = player.getVipTierExpiration();
			if (expiration > System.currentTimeMillis()) {
				vipExpireText = serverTimeFormat.format(Date.from(Instant.ofEpochMilli(expiration)));
			}
		}

		return html.replace("%server_time%", serverTime).replace("%game_time%", gameTimeText).replace("%vip_expire%", vipExpireText);
	}

	private static final String DEFAULT_LINK = "https://l2emerge.com/";
	private static String applyVoteReplacements(final String html, final Player player) {
		if (html == null) {
			return null;
		}

		final int siteOrdinal = VoteSite.HOPZONE.ordinal();
		final VoteManager voteManager = VoteManager.getInatance();
		final boolean canClaim = voteManager.checkIndividualAvailableVote(player, siteOrdinal);

		String nextClaim = "Available now";
		if (!canClaim) {
			final String remaining = voteManager.getTimeRemainingWithSampleFormat(player, siteOrdinal);
			if (!remaining.isEmpty()) {
				nextClaim = remaining;
			}
		}

		String voteLink = DEFAULT_LINK;
		final VoteSiteDef voteSiteDef = VoteSiteData.getInstance().getSites().get(siteOrdinal);
		if (voteSiteDef != null) {
			final String url = voteSiteDef.getUrl(player);
			if (url != null && !url.isEmpty()) {
				voteLink = url;
			}
		}

		final StringBuilder rewards = new StringBuilder();
		for (final RewardVote reward : VoteSiteData.getInstance().getRewards(siteOrdinal)) {
			if (rewards.length() > 0) {
				rewards.append(", ");
			}
			final ItemTemplate template = ItemData.getInstance().getTemplate(reward.getItemId());
			rewards.append(reward.getItemCount()).append("x ").append((template != null) ? template.getName() : ("Item " + reward.getItemId()));
		}

		return html.replace("%vote_link%", voteLink).replace("%vote_reward%", rewards.toString()).replace("%vote_status%", canClaim ? "Reward ready to claim"
			: "Reward already claimed").replace("%vote_next_time%", nextClaim).replace("%vote_bonus_buffs%", "Bless of Queen, Gift of Queen, Bless of Seraphim, Gift of Seraphim, Holy Resist, Unholy Resist");
	}
}