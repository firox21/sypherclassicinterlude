package handlers.communityboard;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import org.syphercore.Config;
import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.SpawnTable;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.data.xml.SpawnData;
import org.syphercore.gameserver.enums.DropType;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.instancemanager.DBSpawnManager;
import org.syphercore.gameserver.instancemanager.GrandBossManager;
import org.syphercore.gameserver.model.Location;
import org.syphercore.gameserver.model.Spawn;
import org.syphercore.gameserver.model.StatSet;
import org.syphercore.gameserver.model.actor.Npc;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.holders.DropGroupHolder;
import org.syphercore.gameserver.model.holders.DropHolder;
import org.syphercore.gameserver.model.holders.MinionHolder;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.item.type.CrystalType;
import org.syphercore.gameserver.model.item.type.EtcItemType;
import org.syphercore.gameserver.model.spawns.NpcSpawnTemplate;
import org.syphercore.gameserver.model.stats.Stat;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.network.serverpackets.ShowMiniMap;

/**
 * @reworked by THEWIZARDLIZ (April 21, 2026)
 */
public class DropSearchBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbssearchtool"
	};
	private static final String HTML_DIR = "data/html/CommunityBoard/Custom/dropsearch/";
	private static final String ROW_BG_A = "1B1916";
	private static final String ROW_BG_B = "2B2620";
	private static final String GREEN_FORE = "L2UI_CT1.Button_DF_Down";
	private static final String GREEN_BACK = "L2UI_CT1.Button_DF_Down";
	private static final String BROWN_FORE = "L2UI_CT1.Button_DF";
	private static final String BROWN_BACK = "L2UI_CT1.Button_DF_Down";

	/** Same pagination button fragments as RaidBoard (boss HTML dir). */
	private static final String PAGINATION_HTML_DIR = "data/html/CommunityBoard/Custom/boss/";
	private static final String RAIDBOSS_PAGINATION_ACTION = "bypass -h _bbsboss page %page%";
	private static final String PAGINATION_ACTION_DROPS = "bypass -h _bbssearchtool;dropspage;%page%";
	private static final String PAGINATION_ACTION_ITEMS = "bypass -h _bbssearchtool;itemspage;%page%";
	private static final String PAGINATION_ACTION_NPCS = "bypass -h _bbssearchtool;npcspage;%page%";
	private static final String PAGINATION_ACTION_NPC_DETAILS = "bypass -h _bbssearchtool;page;npcdetails;%page%";

	private static final String QV_ITEMS_PAGE = "@ds_items_page";
	private static final String QV_DROPS_PAGE = "@ds_drops_page";
	private static final String QV_NPCS_PAGE = "@ds_npcs_page";
	private static final String QV_NPC_DROP_PAGE = "@ds_npc_drop_page";
	private static final String QV_ITEM_ID = "@ds_item_id";
	private static final String QV_NPC_ID = "@ds_npc_id";
	private static final String QV_SEARCH_TEXT = "@ds_text";
	private static final String QV_IS_SPOIL = "@ds_is_spoil";
	private static final String QV_IS_NPC_SPOIL = "@ds_is_npc_spoil";
	private static final String QV_SORT_TYPE = "@ds_sort_type";
	private static final String QV_SORT_DIR = "@ds_sort_dir";

	private static final int PAGE_SIZE_DROPS = 10;
	private static final int PAGE_SIZE_NPCS = 10;
	private static final int PAGE_SIZE_ITEMS = 9;
	private static final int PAGE_SIZE_NPC_DROPS = 7;
	private static final int MAX_INTERLUDE_NPC_LEVEL = 87;
	/** Items above this id are listed when a monster of this world drops them, like the Cloak Fragment. */
	private static final int MAX_INTERLUDE_ITEM_ID = 9999;
	/** Raid bosses without a spawn entry that scripts do spawn: Chaos Golem, Benom, Anakazel (Dimensional Rift), Daimon, Bumbalump, Nastron, Ashutar, Eilhalder, Sirra, her Captain and Sailren. */
	private static final Set<Integer> SCRIPT_RAID_BOSSES = Set.of(25512, 29054, 25333, 25334, 25335, 25336, 25337, 25338, 25290, 25296, 25306, 25316, 25328, 29056, 29060, 29065);
	private static final int[] QUEST_CATEGORY_ITEM_IDS = {
		1248, 3447, 3852, 3858, 3874, 4295, 4673, 5011, 6007, 6008, 6009, 6010, 6013, 6017, 6018, 6020, 6029, 6031, 6033, 7080, 7081, 7186, 7187, 7211, 7212, 7213, 7214, 7215, 7216, 7217, 7218, 7219, 7220, 7221, 7222, 7223, 7224, 7225, 7226, 7227, 7228, 7229, 7230, 7233, 7234, 7248, 9910, 9911
	};

	private enum SortField {
		NONE,
		LEVEL,
		NAME,
		AMOUNT,
		CHANCE
	}

	private enum SortDir {
		NONE,
		ASC,
		DESC;

		SortDir toggle() {
			return switch (this) {
				case NONE -> ASC;
				case ASC -> DESC;
				case DESC -> NONE;
			};
		}
	}

	private enum Category {
		MATERIALS("materials", "Materials"),
		RECIPES("recipes", "Recipes"),
		PARTS("parts", "Parts"),
		ENCHANTS("enchants", "Enchants"),
		LIFE_STONES("lifestones", "Life Stones"),
		ATTRIBUTE("attribute", "Attribute"),
		DYES("dyes", "Dyes"),
		QUEST("quest", "Quest"),
		AS_GRADE("asgrade", "A/S Grade");

		final String id;
		final String label;

		Category(final String id, final String label) {
			this.id = id;
			this.label = label;
		}

		static Category fromId(final String id) {
			for (final Category category : values()) {
				if (category.id.equalsIgnoreCase(id))
					return category;
			}
			return null;
		}
	}

	private final class CBDropHolder {
		final int itemId;
		final int npcId;
		final byte npcLevel;
		final String npcName;
		final long min;
		final long max;
		final double chance;
		final boolean isSpoil;
		final boolean isRaid;
		final boolean isEpic;
		/** Pooled drops from {@link NpcTemplate#getDropGroups()}; {@code 0} for flat/spoil rows. */
		final int dropGroupOrdinal;
		final boolean isDropGroupHeader;
		double chanceMultiplier = 1;
		double dropMultiplier = 1;

		CBDropHolder(final NpcTemplate npcTemplate, final DropHolder dropHolder) {
			isDropGroupHeader = false;
			dropGroupOrdinal = 0;
			isSpoil = dropHolder.getDropType() == DropType.SPOIL;
			itemId = dropHolder.getItemId();
			npcId = npcTemplate.getId();
			npcName = npcTemplate.getName();
			npcLevel = npcTemplate.getLevel();
			min = dropHolder.getMin();
			max = dropHolder.getMax();
			chance = dropHolder.getChance();
			isRaid = npcTemplate.isRaid();
			isEpic = npcTemplate.isType("GrandBoss");
		}

		CBDropHolder(final NpcTemplate npcTemplate, final int groupOrdinal, final double groupChancePercent) {
			isDropGroupHeader = true;
			dropGroupOrdinal = groupOrdinal;
			isSpoil = false;
			itemId = -1;
			npcId = npcTemplate.getId();
			npcName = npcTemplate.getName();
			npcLevel = npcTemplate.getLevel();
			min = 0;
			max = 0;
			chance = groupChancePercent;
			isRaid = npcTemplate.isRaid();
			isEpic = npcTemplate.isType("GrandBoss");
		}
	}

	private record QuestSource(int npcId, int itemId, double chance) {
	}

	private final Map<Integer, List<CBDropHolder>> DROP_INDEX_CACHE = new HashMap<>();
	private final Map<Integer, ItemTemplate> ITEMS_CACHE = new HashMap<>();
	private final Map<Integer, List<CBDropHolder>> NPC_DROP_CACHE = new HashMap<>();
	/** Monsters that the search lists. */
	private final Map<Integer, NpcTemplate> NPCS_CACHE = new HashMap<>();
	/** Everything that has a drop list window, listed in the search or not. */
	private final Map<Integer, NpcTemplate> NPC_TEMPLATES = new HashMap<>();
	private static final String[] MINION_KEYS = {
		"Privates", "Privates1", "Privates2", "Privates3"
	};
	private static final QuestSource[] QUEST_SOURCES = {
		new QuestSource(21066, 6010, 44.2),
		new QuestSource(21115, 6009, 47),
		new QuestSource(20828, 6008, 68),
		new QuestSource(20822, 6007, 66.4),
		new QuestSource(20822, 6018, 18),
		new QuestSource(21061, 6013, 10.4)
	};

	private boolean indexBuilt = false;

	/**
	 * Built at the first request and not in the constructor: scripts load before the spawns do,
	 * and the index needs the spawns to know which monsters exist in this world.
	 */
	private synchronized void ensureDropIndex() {
		if (indexBuilt)
			return;
		buildDropIndex();
		indexBuilt = true;
	}

	private void buildDropIndex() {
		final Set<Integer> spawnedNpcIds = getSpawnedNpcIds();
		final Set<Integer> spawnedItemIds = new HashSet<>();
		for (final int npcId : spawnedNpcIds) {
			final NpcTemplate npcTemplate = NpcData.getInstance().getTemplate(npcId);
			if (npcTemplate != null)
				spawnedItemIds.addAll(getAllDropItemIds(npcTemplate));
		}

		for (final NpcTemplate npcTemplate : NpcData.getInstance().getAllTemplates().values()) {
			final Set<Integer> itemIds = getAllDropItemIds(npcTemplate);
			if (itemIds.isEmpty() && npcTemplate.isNpc())
				continue;

			// Every drop list can be opened from the monster itself, the search only lists monsters of this world.
			final boolean listed = isListedNpc(npcTemplate, spawnedNpcIds, itemIds, spawnedItemIds);
			NPC_DROP_CACHE.put(npcTemplate.getId(), new ArrayList<>());
			NPC_TEMPLATES.put(npcTemplate.getId(), npcTemplate);
			if (listed)
				NPCS_CACHE.put(npcTemplate.getId(), npcTemplate);

			final List<DropHolder> dropList = npcTemplate.getDropList();
			if (dropList != null) {
				for (final DropHolder dropHolder : dropList)
					addToDropIndex(npcTemplate, dropHolder, listed);
			}
			final List<DropGroupHolder> dropGroups = npcTemplate.getDropGroups();
			if (dropGroups != null) {
				int groupOrdinal = 1;
				for (final DropGroupHolder dropGroup : dropGroups) {
					// Herbs are not shown, so a group of herbs gets no header either.
					if (dropGroup.getDropList().stream().allMatch(dropHolder -> isHerbItem(dropHolder.getItemId())))
						continue;
					NPC_DROP_CACHE.get(npcTemplate.getId()).add(new CBDropHolder(npcTemplate, groupOrdinal, dropGroup.getChance()));
					final double groupChanceFactor = dropGroup.getChance() / 100;
					for (final DropHolder dropHolder : dropGroup.getDropList())
						addToDropIndex(npcTemplate, new DropHolder(dropHolder.getDropType(), dropHolder.getItemId(), dropHolder.getMin(), dropHolder.getMax(), dropHolder.getChance() * groupChanceFactor), listed);
					groupOrdinal++;
				}
			}
			final List<DropHolder> spoilList = npcTemplate.getSpoilList();
			if (spoilList != null) {
				for (final DropHolder dropHolder : spoilList)
					addToDropIndex(npcTemplate, dropHolder, listed);
			}
		}
		DROP_INDEX_CACHE.values().forEach(l -> l.sort(Comparator.comparingInt(d -> d.npcLevel)));
		for (final int itemId : DROP_INDEX_CACHE.keySet()) {
			final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
			if (item != null)
				ITEMS_CACHE.put(itemId, item);
		}
	}

	private void addToDropIndex(final NpcTemplate npcTemplate, final DropHolder dropHolder, final boolean listed) {
		final CBDropHolder dHolder = new CBDropHolder(npcTemplate, dropHolder);
		if (listed && dHolder.itemId != Inventory.ADENA_ID)
			DROP_INDEX_CACHE.computeIfAbsent(dHolder.itemId, k -> new ArrayList<>()).add(dHolder);
		NPC_DROP_CACHE.get(npcTemplate.getId()).add(dHolder);
	}

	private static final Set<Integer> getAllDropItemIds(final NpcTemplate npcTemplate) {
		final Set<Integer> itemIds = new HashSet<>();
		if (npcTemplate.getDropList() != null)
			npcTemplate.getDropList().forEach(dropHolder -> itemIds.add(dropHolder.getItemId()));
		if (npcTemplate.getSpoilList() != null)
			npcTemplate.getSpoilList().forEach(dropHolder -> itemIds.add(dropHolder.getItemId()));
		if (npcTemplate.getDropGroups() != null)
			npcTemplate.getDropGroups().forEach(dropGroup -> dropGroup.getDropList().forEach(dropHolder -> itemIds.add(dropHolder.getItemId())));
		return itemIds;
	}

	/** Every NPC with a spawn entry, their minions, and the raid and grand bosses kept in the database. */
	private static final Set<Integer> getSpawnedNpcIds() {
		final Set<Integer> npcIds = new HashSet<>();
		for (final NpcSpawnTemplate spawn : SpawnData.getInstance().getNpcSpawns(spawnTemplate -> true)) {
			npcIds.add(spawn.getId());
			if (spawn.getMinions() != null)
				spawn.getMinions().forEach(minion -> npcIds.add(minion.getId()));
		}
		npcIds.addAll(DBSpawnManager.getInstance().getSpawns().keySet());
		npcIds.addAll(GrandBossManager.getInstance().getTrackedBossIds());
		for (final int npcId : new ArrayList<>(npcIds)) {
			final NpcTemplate npcTemplate = NpcData.getInstance().getTemplate(npcId);
			if (npcTemplate == null || npcTemplate.getParameters() == null)
				continue;
			for (final String key : MINION_KEYS) {
				for (final MinionHolder minion : npcTemplate.getParameters().getMinionList(key))
					npcIds.add(minion.getId());
			}
		}
		return npcIds;
	}

	private static final boolean isListedNpc(final NpcTemplate npcTemplate, final Set<Integer> spawnedNpcIds, final Set<Integer> itemIds, final Set<Integer> spawnedItemIds) {
		if (npcTemplate.isNpc())
			return false;
		if (spawnedNpcIds.contains(npcTemplate.getId()))
			return true;
		// Not in the spawn data: scripts may still spawn it (rift, festival, polymorphs), unless it belongs to a later chronicle.
		if (npcTemplate.isType("RaidBoss"))
			return SCRIPT_RAID_BOSSES.contains(npcTemplate.getId());
		return npcTemplate.getLevel() <= MAX_INTERLUDE_NPC_LEVEL && itemIds.stream().allMatch(itemId -> itemId <= MAX_INTERLUDE_ITEM_ID || spawnedItemIds.contains(itemId));
	}

	public @Override final String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		try {
			ensureDropIndex();
			final String[] parts = command.split(";", 4);
			if (parts.length < 2 || parts[1].trim().isEmpty() || parts[1].trim().equalsIgnoreCase("main")) {
				showMainLanding(player);
				return false;
			}
			return switch (parts[1]) {
				case "page" -> {
					if (parts.length < 4)
						yield false;
					final int pageNum = parseInt(parts[3], -1);
					if ("npcdetails".equals(parts[2]) && pageNum >= 1) {
						player.getQuickVariables().set(QV_NPC_DROP_PAGE, pageNum);
						showNpcDropsPage(player);
					}
					yield true;
				}
				case "sort" -> {
					if (parts.length < 4)
						yield false;
					final SortField newField = switch (parts[3]) {
						case "level" -> SortField.LEVEL;
						case "name" -> SortField.NAME;
						case "amount" -> SortField.AMOUNT;
						case "chance" -> SortField.CHANCE;
						default -> SortField.NONE;
					};
					applySort(player, newField);
					switch (parts[2]) {
						case "drops" -> showDropsPage(player);
						case "npcs" -> showNpcSearchPage(player);
					}
					yield true;
				}
				case "search_monster" -> {
					player.getQuickVariables().set(QV_SEARCH_TEXT, parts.length >= 3 ? parts[2].trim() : "");
					player.getQuickVariables().set(QV_NPCS_PAGE, 1);
					showNpcSearchPage(player);
					yield true;
				}
				case "search_item" -> {
					player.getQuickVariables().set(QV_SEARCH_TEXT, parts.length >= 3 ? parts[2].trim() : "");
					player.getQuickVariables().set(QV_ITEMS_PAGE, 1);
					showItemSearchPage(player);
					yield true;
				}
				case "category" -> {
					final Category category = parts.length >= 3 ? Category.fromId(parts[2].trim()) : null;
					if (category == null)
						yield false;
					player.getQuickVariables().set(QV_SEARCH_TEXT, "category " + category.id);
					player.getQuickVariables().set(QV_ITEMS_PAGE, 1);
					showItemSearchPage(player);
					yield true;
				}
				case "itemspage" -> {
					final int page = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (page < 1)
						yield false;
					player.getQuickVariables().set(QV_ITEMS_PAGE, page);
					showItemSearchPage(player);
					yield true;
				}
				case "npcspage" -> {
					final int page = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (page < 1)
						yield false;
					player.getQuickVariables().set(QV_NPCS_PAGE, page);
					showNpcSearchPage(player);
					yield true;
				}
				case "dropspage" -> {
					final int page = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (page < 1)
						yield false;
					player.getQuickVariables().set(QV_DROPS_PAGE, page);
					showDropsPage(player);
					yield true;
				}
				case "showspoil" -> {
					final int itemId = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (itemId < 1)
						yield false;
					player.getQuickVariables().set(QV_ITEM_ID, itemId);
					player.getQuickVariables().set(QV_IS_SPOIL, 1);
					player.getQuickVariables().set(QV_DROPS_PAGE, 1);
					showDropsPage(player);
					yield true;
				}
				case "showdrop" -> {
					final int itemId = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (itemId < 1)
						yield false;
					player.getQuickVariables().set(QV_ITEM_ID, itemId);
					player.getQuickVariables().set(QV_IS_SPOIL, 0);
					player.getQuickVariables().set(QV_DROPS_PAGE, 1);
					showDropsPage(player);
					yield true;
				}
				case "showdroplist" -> {
					final int id = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (id < 1)
						yield false;
					player.getQuickVariables().set(QV_NPC_ID, id);
					player.getQuickVariables().set(QV_IS_NPC_SPOIL, 0);
					player.getQuickVariables().set(QV_NPC_DROP_PAGE, 1);
					showNpcDropsPage(player);
					yield true;
				}
				case "showspoillist" -> {
					final int id = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (id < 1)
						yield false;
					player.getQuickVariables().set(QV_NPC_ID, id);
					player.getQuickVariables().set(QV_IS_NPC_SPOIL, 1);
					player.getQuickVariables().set(QV_NPC_DROP_PAGE, 1);
					showNpcDropsPage(player);
					yield true;
				}
				case "showlocation" -> {
					final int npcId = parseInt(parts.length >= 3 ? parts[2] : "", -1);
					if (npcId < 1 || !NPCS_CACHE.containsKey(npcId)) {
						player.sendMessage("Invalid NPC.");
						yield false;
					}
					final Location location = findNpcLocation(npcId);
					if (location == null) {
						player.sendMessage("Location is not available for this monster.");
					}
					else {
						player.sendPacket(new ShowMiniMap(1665));
						player.getRadar().addMarker(location.getX(), location.getY(), location.getZ());
					}
					if (parts.length >= 4) {
						switch (parts[3]) {
							case "drops" -> showDropsPage(player);
							case "npcs" -> showNpcSearchPage(player);
						}
					}
					yield true;
				}
				default -> false;
			};
		} catch (final Exception e) {
			player.sendMessage("An error occurred while processing the command.");
			return false;
		}
	}

	private static void applySort(final Player player, final SortField newField) {
		final SortField current = fromOrdinal(SortField.values(), player.getQuickVariables().getInt(QV_SORT_TYPE), SortField.NONE);
		if (current == newField) {
			final SortDir dir = fromOrdinal(SortDir.values(), player.getQuickVariables().getInt(QV_SORT_DIR), SortDir.NONE);
			player.getQuickVariables().set(QV_SORT_DIR, dir.toggle().ordinal());
		}
		else {
			player.getQuickVariables().set(QV_SORT_TYPE, newField.ordinal());
			player.getQuickVariables().set(QV_SORT_DIR, SortDir.ASC.ordinal());
		}
	}

	private static final <T> T fromOrdinal(final T[] values, final int ord, final T fallback) {
		return ord >= 0 && ord < values.length ? values[ord] : fallback;
	}

	private static final int parseInt(final String s, final int fallback) {
		try {
			return Integer.parseInt(s.trim());
		} catch (final NumberFormatException e) {
			return fallback;
		}
	}

	private static final boolean isHerbItem(final int itemId) {
		final ItemTemplate tpl = ItemData.getInstance().getTemplate(itemId);
		return tpl != null && tpl.hasExImmediateEffect();
	}

	private void applyRateMultiplier(final Player player, final CBDropHolder dropHolder) {
		if (dropHolder.isDropGroupHeader)
			return;

		final double dropAmountBonus = player.getStat().getMul(Stat.BONUS_DROP_AMOUNT, 1);
		final double dropRateBonus = player.getStat().getMul(Stat.BONUS_DROP_RATE, 1);
		double rateChance = 1;
		double rateAmount = 1;

		if (dropHolder.isSpoil) {
			rateChance = Config.RATE_SPOIL_DROP_CHANCE_MULTIPLIER * player.getStat().getMul(Stat.BONUS_SPOIL_RATE, 1);
			rateAmount = Config.RATE_SPOIL_DROP_AMOUNT_MULTIPLIER;
			if (Config.PREMIUM_SYSTEM_ENABLED && player.hasPremiumStatus()) {
				rateChance *= Config.PREMIUM_RATE_SPOIL_CHANCE;
				rateAmount *= Config.PREMIUM_RATE_SPOIL_AMOUNT;
			}
		}
		else {
			final ItemTemplate item = ItemData.getInstance().getTemplate(dropHolder.itemId);
			if (Config.RATE_DROP_CHANCE_BY_ID.get(dropHolder.itemId) != null)
				rateChance *= Config.RATE_DROP_CHANCE_BY_ID.get(dropHolder.itemId);
			else if (item.hasExImmediateEffect())
				rateChance *= Config.RATE_HERB_DROP_CHANCE_MULTIPLIER;
			else if (dropHolder.isRaid)
				rateChance *= dropHolder.isEpic ? Config.RATE_EPIC_DROP_CHANCE_MULTIPLIER : Config.RATE_RAID_DROP_CHANCE_MULTIPLIER;
			else
				rateChance *= Config.RATE_DEATH_DROP_CHANCE_MULTIPLIER;

			if (Config.RATE_DROP_AMOUNT_BY_ID.get(dropHolder.itemId) != null)
				rateAmount *= Config.RATE_DROP_AMOUNT_BY_ID.get(dropHolder.itemId);
			else if (item.hasExImmediateEffect())
				rateAmount *= Config.RATE_HERB_DROP_AMOUNT_MULTIPLIER;
			else if (dropHolder.isRaid)
				rateAmount *= dropHolder.isEpic ? Config.RATE_EPIC_DROP_AMOUNT_MULTIPLIER : Config.RATE_RAID_DROP_AMOUNT_MULTIPLIER;
			else
				rateAmount *= Config.RATE_DEATH_DROP_AMOUNT_MULTIPLIER;

			if (Config.PREMIUM_SYSTEM_ENABLED && player.hasPremiumStatus()) {
				final var premiumChance = Config.PREMIUM_RATE_DROP_CHANCE_BY_ID.get(dropHolder.itemId);
				if (premiumChance != null)
					rateChance *= premiumChance;
				else if (!item.hasExImmediateEffect() && !dropHolder.isRaid)
					rateChance *= Config.PREMIUM_RATE_DROP_CHANCE;
				final var premiumAmount = Config.PREMIUM_RATE_DROP_AMOUNT_BY_ID.get(dropHolder.itemId);
				if (premiumAmount != null)
					rateAmount *= premiumAmount;
				else if (!item.hasExImmediateEffect() && !dropHolder.isRaid)
					rateAmount *= Config.PREMIUM_RATE_DROP_AMOUNT;
			}

			rateAmount *= dropAmountBonus;
			if (dropHolder.itemId == Inventory.ADENA_ID)
				rateAmount *= player.getStat().getMul(Stat.BONUS_DROP_ADENA, 1);
			else
				rateChance *= dropRateBonus;
		}

		dropHolder.chanceMultiplier = rateChance;
		dropHolder.dropMultiplier = rateAmount;
	}

	private final List<CBDropHolder> getSortedDrops(final Player player) {
		final int itemId = player.getQuickVariables().getInt(QV_ITEM_ID);
		final boolean isSpoil = player.getQuickVariables().getInt(QV_IS_SPOIL) == 1;
		final List<CBDropHolder> source = DROP_INDEX_CACHE.get(itemId);
		final SortField field = fromOrdinal(SortField.values(), player.getQuickVariables().getInt(QV_SORT_TYPE), SortField.NONE);
		final SortDir dir = fromOrdinal(SortDir.values(), player.getQuickVariables().getInt(QV_SORT_DIR), SortDir.NONE);
		final List<CBDropHolder> result = source == null ? new ArrayList<>() : source.stream().filter(x -> x.isSpoil == isSpoil).collect(Collectors.toCollection(ArrayList::new));
		result.sort(buildDropComparator(field, dir));
		return result;
	}

	private static final Comparator<CBDropHolder> buildDropComparator(final SortField field, final SortDir dir) {
		final Comparator<CBDropHolder> base = switch (field) {
			case NAME -> Comparator.comparing(h -> h.npcName);
			case LEVEL -> Comparator.comparingInt(h -> h.npcLevel);
			case CHANCE -> Comparator.comparingDouble(h -> h.chance);
			case AMOUNT -> Comparator.comparingLong(h -> h.max);
			default -> (h1, h2) -> 0;
		};
		return dir == SortDir.DESC ? base.reversed() : base;
	}

	private String getQuestSourceInfoRows(final int itemId) {
		final StringBuilder sb = new StringBuilder();
		for (final QuestSource source : QUEST_SOURCES) {
			if (source.itemId() != itemId)
				continue;
			final NpcTemplate npc = NPCS_CACHE.get(source.npcId());
			if (npc == null)
				continue;
			sb.append(sourceInfoRow(Byte.toString(npc.getLevel()), npc.getName(), "Quest", "1", formatQuestChance(source.chance()), locationButton(npc.getId(), "drops"), "<button value=\"List\" action=\"bypass _bbssearchtool;showdroplist;" + npc.getId() + "\" width=48 height=18 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\">"));
		}
		if (sb.length() > 0)
			return sb.toString();
		return switch (itemId) {
			case 6017, 6020 -> sourceInfoRow("-", "Supplier of Reagents", "Quest", "Pouch/Box", "-", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			case 6029 -> sourceInfoRow("-", "Supplier of Reagents", "Mixing", "Moon Dust", "Quicksilver", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			case 6031 -> sourceInfoRow("-", "Supplier of Reagents", "Mixing", "Demonplasm", "Sulfur", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			case 6033 -> sourceInfoRow("-", "Supplier of Reagents", "Mixing", "Fire Essence", "Demonic Essence", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			case 7080 -> sourceInfoRow("-", "Ketra / Varka Alliance", "Quest", "Reward", "Ice Crystal", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			case 7081 -> sourceInfoRow("-", "Ketra / Varka Alliance", "Quest", "Reward", "Divine Stone", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			case 5011 -> sourceInfoRow("-", "Fate's Whisper", "Quest", "Reward", "Subclass", "<font name=hs9 color=606060>-</font>", "<font name=hs9 color=606060>-</font>");
			default -> "";
		};
	}

	private static final String formatQuestChance(final double chance) {
		return chance == (long) chance ? Long.toString((long) chance) + "%" : new DecimalFormat("0.##").format(chance) + "%";
	}

	private static final String sourceInfoRow(final String level, final String source, final String type, final String quantity, final String chance, final String location, final String list) {
		return "<table width=736 height=24 cellpadding=0 cellspacing=0 bgcolor=" + ROW_BG_A + "><tr><td width=6></td><td align=left width=50><font name=hs9 color=96ff00>" + level + "</font></td><td align=left width=250><font name=hs9 color=fbb655>" + source + "</font></td><td align=left width=64><font name=hs9 color=fbb655>" + type + "</font></td><td align=left width=98><font name=hs9 color=00FF00>" + quantity + "</font></td><td align=left width=94><font name=hs9 color=LEVEL>" + chance + "</font></td><td align=center width=86>" + location + "</td><td align=center width=76>" + list + "</td><td width=12></td></tr></table>";
	}

	private final List<Integer> getSortedNpcIds(final Player player) {
		final String search = getSearchText(player).toLowerCase();
		final SortField field = fromOrdinal(SortField.values(), player.getQuickVariables().getInt(QV_SORT_TYPE), SortField.NONE);
		final SortDir dir = fromOrdinal(SortDir.values(), player.getQuickVariables().getInt(QV_SORT_DIR), SortDir.NONE);
		return NPCS_CACHE.entrySet().stream().filter(e -> e.getValue().getName().toLowerCase().contains(search)).sorted(buildNpcComparator(field, dir)).map(Entry::getKey).collect(Collectors.toList());
	}

	private static final Comparator<Entry<Integer, NpcTemplate>> buildNpcComparator(final SortField field, final SortDir dir) {
		final Comparator<Entry<Integer, NpcTemplate>> base = switch (field) {
			case NAME -> Comparator.comparing(e -> e.getValue().getName());
			case LEVEL -> Comparator.comparingInt(e -> e.getValue().getLevel());
			default -> (e1, e2) -> 0;
		};
		return dir == SortDir.DESC ? base.reversed() : base;
	}

	private void showDropsPage(final Player player) {
		final int itemId = player.getQuickVariables().getInt(QV_ITEM_ID);
		final ItemTemplate item = getItemTemplate(itemId);
		if (item == null)
			return;

		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "main_drops.html");
		final List<CBDropHolder> drops = getSortedDrops(player);
		final StringBuilder sbRows = new StringBuilder();
		final String dropTypeLabel = player.getQuickVariables().getInt(QV_IS_SPOIL) == 1 ? "Spoil" : "Drop";

		if (drops.isEmpty()) {
			final String sourceInfo = getQuestSourceInfoRows(itemId);
			if (sourceInfo.isEmpty())
				sbRows.append("<br><br><br><br><br><br><center><font color=FF0000 name=ScreenMessageLarge>No source information available for this item.</font></center>");
			else
				sbRows.append(sourceInfo);
		}
		else {
			final String rowTemplate = HtmCache.getInstance().getHtm(player, HTML_DIR + "npc_drop_template.html");
			final DecimalFormat chanceFormat = new DecimalFormat("0.00##");
			final int currentPage = clampPage(player.getQuickVariables().getInt(QV_DROPS_PAGE), drops.size(), PAGE_SIZE_DROPS);
			player.getQuickVariables().set(QV_DROPS_PAGE, currentPage);
			final int start = (currentPage - 1) * PAGE_SIZE_DROPS;
			final int end = Math.min(start + PAGE_SIZE_DROPS, drops.size());

			for (int i = start; i < end; i++) {
				final CBDropHolder d = drops.get(i);
				applyRateMultiplier(player, d);
				final double effectiveChance = Math.min(d.chance * d.chanceMultiplier, 100);
				final String rowBg = ((i - start) % 2 == 0) ? ROW_BG_A : ROW_BG_B;
				sbRows.append(rowTemplate.replace("%row_bg%", rowBg).replace("%npclvl%", Byte.toString(d.npcLevel)).replace("%npcid%", Integer.toString(d.npcId)).replace("%ncpname%", d.npcName).replace("%droptype%", dropTypeLabel).replace("%dropamout%", formatAmount(d.min, d.max, d.dropMultiplier)).replace("%dropchance%", chanceFormat.format(effectiveChance)
					+ "%").replace("%location_button%", locationButton(d.npcId, "drops")));
				d.chanceMultiplier = 1;
				d.dropMultiplier = 1;
			}
		}

		final SortField field = fromOrdinal(SortField.values(), player.getQuickVariables().getInt(QV_SORT_TYPE), SortField.NONE);
		final String sortIcon = sortDirIcon(fromOrdinal(SortDir.values(), player.getQuickVariables().getInt(QV_SORT_DIR), SortDir.NONE));
		final int totalDropPages = drops.isEmpty() ? 1 : Math.max(1, (int) Math.ceil((double) drops.size() / PAGE_SIZE_DROPS));
		final int dropPage = drops.isEmpty() ? 1 : player.getQuickVariables().getInt(QV_DROPS_PAGE);
		final String pagesHtml = buildPagination(PAGINATION_ACTION_DROPS, dropPage, totalDropPages, 736);
		html = html.replace("%category_tabs%", buildCategoryTabs(null)).replace("%searchResult%", sbRows.toString()).replace("%pages%", pagesHtml).replace("%itemicon%", item.getIcon()).replace("%itemname%", item.getName()).replace("%droptype%", dropTypeLabel).replace("%sorticon1%", field == SortField.LEVEL
			? sortIcon
			: "").replace("%sorticon2%", field == SortField.NAME ? sortIcon : "").replace("%sorticon3%", field == SortField.AMOUNT ? sortIcon : "").replace("%sorticon4%", field == SortField.CHANCE ? sortIcon : "");
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showMainLanding(final Player player) {
		player.getQuickVariables().set(QV_SEARCH_TEXT, "");
		player.getQuickVariables().set(QV_ITEMS_PAGE, 1);
		player.getQuickVariables().set(QV_NPCS_PAGE, 1);
		player.getQuickVariables().set(QV_DROPS_PAGE, 1);
		player.getQuickVariables().set(QV_SORT_TYPE, SortField.NONE.ordinal());
		player.getQuickVariables().set(QV_SORT_DIR, SortDir.NONE.ordinal());

		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "main.html");
		if (html == null)
			html = "";

		html = html.replace("%category_tabs%", buildCategoryTabs(null)).replace("%searchResult%", "<br><center><font name=hs9 color=b5a483>Nothing listed yet. Type a name above, then Monster or Item.</font></center><br>").replace("%pages%", "").replace("%searchtext%", "");
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showItemSearchPage(final Player player) {
		final String searchText = getSearchText(player);
		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "main.html");

		List<Integer> items = new ArrayList<>();
		final Category category = getSearchCategory(searchText);
		if (category != null) {
			items = getCategoryItemIds(category);
		}
		else if (searchText.contains("itemlist ")) {
			for (final String token : searchText.split("itemlist ")[1].split(" ")) {
				final int id = parseInt(token, -1);
				if (id > 0 && getItemTemplate(id) != null)
					items.add(id);
			}
		}
		if (items.isEmpty() && category == null) {
			items = ITEMS_CACHE.entrySet().stream().filter(x -> x.getValue().getName().toLowerCase().contains(searchText.toLowerCase())).sorted((e1, e2) -> Long.compare(e2.getValue().getBodyPart(), e1.getValue().getBodyPart())).map(Entry::getKey).collect(Collectors.toList());
		}

		final StringBuilder sbRows = new StringBuilder();
		if (items.isEmpty()) {
			sbRows.append("<br><br><br><br><br><br><br><br><center><font color=FF0000 name=ScreenMessageLarge>No Results</font></center>");
		}
		else {
			final String rowTemplate = HtmCache.getInstance().getHtm(player, HTML_DIR + "item-template.html");
			final int currentPage = clampPage(player.getQuickVariables().getInt(QV_ITEMS_PAGE), items.size(), PAGE_SIZE_ITEMS);
			player.getQuickVariables().set(QV_ITEMS_PAGE, currentPage);
			final int start = (currentPage - 1) * PAGE_SIZE_ITEMS;
			final int end = Math.min(start + PAGE_SIZE_ITEMS, items.size());

			for (int i = start; i < end; i++) {
				final ItemTemplate item = getItemTemplate(items.get(i));
				if (item == null)
					continue;
				final String rowBg = ((i - start) % 2 == 0) ? ROW_BG_A : ROW_BG_B;
				final String icon = item.getIcon() != null ? item.getIcon() : "icon.etc_question_mark_i00";
				sbRows.append(rowTemplate.replace("%row_bg%", rowBg).replace("%itemname%", item.getName()).replace("%itemid%", Integer.toString(item.getId())).replace("%icon%", icon));
			}
		}

		final int totalItemPages = items.isEmpty() ? 1 : Math.max(1, (int) Math.ceil((double) items.size() / PAGE_SIZE_ITEMS));
		final int itemPage = items.isEmpty() ? 1 : player.getQuickVariables().getInt(QV_ITEMS_PAGE);
		final String pagesHtml = buildPagination(PAGINATION_ACTION_ITEMS, itemPage, totalItemPages, 736);
		html = html.replace("%category_tabs%", buildCategoryTabs(category)).replace("%searchResult%", sbRows.toString()).replace("%pages%", pagesHtml).replace("%searchtext%", displaySearchText(searchText, category));
		CommunityBoardHandler.separateAndSend(html, player);
	}

	private void showNpcSearchPage(final Player player) {
		final String searchText = getSearchText(player);
		String html = HtmCache.getInstance().getHtm(player, HTML_DIR + "main_npcs.html");

		final List<Integer> npcs = getSortedNpcIds(player);
		final StringBuilder sbRows = new StringBuilder();

		if (npcs.isEmpty()) {
			sbRows.append("<br><br><br><br><br><br><br><br><center><font color=FF0000 name=ScreenMessageLarge>No Results</font></center>");
		}
		else {
			final String rowTemplate = HtmCache.getInstance().getHtm(player, HTML_DIR + "npc_template.html");
			final int currentPage = clampPage(player.getQuickVariables().getInt(QV_NPCS_PAGE), npcs.size(), PAGE_SIZE_NPCS);
			player.getQuickVariables().set(QV_NPCS_PAGE, currentPage);
			final int start = (currentPage - 1) * PAGE_SIZE_NPCS;
			final int end = Math.min(start + PAGE_SIZE_NPCS, npcs.size());

			for (int i = start; i < end; i++) {
				final NpcTemplate npc = NPCS_CACHE.get(npcs.get(i));
				final boolean isRaidType = npc.getType().equals("RaidBoss") || npc.getType().equals("GrandBoss");
				final String rowBg = ((i - start) % 2 == 0) ? ROW_BG_A : ROW_BG_B;
				sbRows.append(rowTemplate.replace("%row_bg%", rowBg).replace("%npcname%", isRaidType ? npc.getName() + " (RB)" : npc.getName()).replace("%nameColor%", isRaidType ? "color=LEVEL"
					: "color=ffffff").replace("%npclvl%", Byte.toString(npc.getLevel())).replace("%npcid%", Integer.toString(npc.getId())).replace("%location_button%", locationButton(npc.getId(), "npcs")));
			}
		}

		final SortField field = fromOrdinal(SortField.values(), player.getQuickVariables().getInt(QV_SORT_TYPE), SortField.NONE);
		final String sortIcon = sortDirIcon(fromOrdinal(SortDir.values(), player.getQuickVariables().getInt(QV_SORT_DIR), SortDir.NONE));
		final int totalNpcPages = npcs.isEmpty() ? 1 : Math.max(1, (int) Math.ceil((double) npcs.size() / PAGE_SIZE_NPCS));
		final int npcPage = npcs.isEmpty() ? 1 : player.getQuickVariables().getInt(QV_NPCS_PAGE);
		final String pagesHtml = buildPagination(PAGINATION_ACTION_NPCS, npcPage, totalNpcPages, 736);
		html = html.replace("%category_tabs%", buildCategoryTabs(null)).replace("%searchResult%", sbRows.toString()).replace("%searchtext%", displaySearchText(searchText, null)).replace("%pages%", pagesHtml).replace("%sorticon1%", field == SortField.LEVEL
			? sortIcon
			: "").replace("%sorticon2%", field == SortField.NAME ? sortIcon : "");
		CommunityBoardHandler.separateAndSend(html, player);
	}

	public void showNpcDropsPage(final Player player, final int htmlNpcObjectId) {
		final int npcId = player.getQuickVariables().getInt(QV_NPC_ID);
		final NpcTemplate npc = NPC_TEMPLATES.get(npcId);
		final List<CBDropHolder> allDrops = NPC_DROP_CACHE.get(npcId);
		if (npc == null || allDrops == null)
			return;

		final boolean isSpoil = player.getQuickVariables().getInt(QV_IS_NPC_SPOIL) == 1;
		final List<CBDropHolder> drops = allDrops.stream().filter(x -> x.isSpoil == isSpoil).filter(x -> x.isDropGroupHeader || !isHerbItem(x.itemId)).collect(Collectors.toList());
		final int currentPage = clampPage(player.getQuickVariables().getInt(QV_NPC_DROP_PAGE), drops.size(), PAGE_SIZE_NPC_DROPS);
		player.getQuickVariables().set(QV_NPC_DROP_PAGE, currentPage);

		String page = HtmCache.getInstance().getHtm(player, HTML_DIR + "html-droplist.html");
		if (page == null)
			return;

		final String dropTemplate = HtmCache.getInstance().getHtm(player, HTML_DIR + "drop_template.html");
		final String groupRowTemplate = HtmCache.getInstance().getHtm(player, HTML_DIR + "drop_group_row.html");
		final DecimalFormat chanceFormat = new DecimalFormat("0.00##");
		final int start = (currentPage - 1) * PAGE_SIZE_NPC_DROPS;
		final int end = Math.min(start + PAGE_SIZE_NPC_DROPS, drops.size());
		final StringBuilder sb = new StringBuilder();

		if (drops.isEmpty())
			sb.append("<br><center><font color=FFAA00>No entries for this tab.</font></center>");
		else if (dropTemplate == null)
			sb.append("<br><center><font color=FF0000>Missing drop_template.html</font></center>");
		else {
			int itemRowVisual = 0;
			for (int i = start; i < end; i++) {
				final CBDropHolder d = drops.get(i);
				if (d.isDropGroupHeader) {
					if (groupRowTemplate != null)
						sb.append(groupRowTemplate.replace("%group_num%", Integer.toString(d.dropGroupOrdinal)).replace("%group_chance%", chanceFormat.format(d.chance)));
					else
						sb.append("<br><font name=hs9 color=LEVEL>Drop group ").append(d.dropGroupOrdinal).append("</font> <font name=hs9 color=b09979>(").append(chanceFormat.format(d.chance)).append("% roll)</font><br>");
					continue;
				}
				final String rowBg = (itemRowVisual % 2 == 0) ? ROW_BG_A : ROW_BG_B;
				itemRowVisual++;
				applyRateMultiplier(player, d);
				final ItemTemplate item = getItemTemplate(d.itemId);
				String itemName = ItemData.getInstance().getTemplate(d.itemId).getName();
				if (itemName.startsWith("Recipe: "))
					itemName = itemName.substring("Recipe: ".length());
				final double effectiveChance = Math.min(d.chance * d.chanceMultiplier, 100);
				final String icon = item != null && item.getIcon() != null ? item.getIcon() : "icon.etc_question_mark_i00";
				sb.append(dropTemplate.replace("%row_bg%", rowBg).replace("%itemname%", formatDropItemName(itemName)).replace("%itemid%", Integer.toString(d.itemId)).replace("%icon%", icon).replace("%dropamout%", formatAmount(d.min, d.max, d.dropMultiplier)).replace("%dropchance%", chanceFormat.format(effectiveChance)
					+ "%"));
				d.chanceMultiplier = 1;
				d.dropMultiplier = 1;
			}
		}

		final int totalNpcDropPages = drops.isEmpty() ? 1 : Math.max(1, (int) Math.ceil((double) drops.size() / PAGE_SIZE_NPC_DROPS));
		final String pagesHtml = buildPagination(PAGINATION_ACTION_NPC_DETAILS, currentPage, totalNpcDropPages, 280);
		page = page.replace("%npcid%", Integer.toString(npcId)).replace("%npcname%", npc.getName()).replace("%pages%", pagesHtml).replace("%droplist%", sb.toString());

		final int objId = htmlNpcObjectId > 0 ? htmlNpcObjectId : 0;
		final NpcHtmlMessage html = new NpcHtmlMessage(objId);
		html.setHtml(page);
		player.sendPacket(html);
	}

	public void showNpcDropsPage(final Player player) {
		showNpcDropsPage(player, 0);
	}

	public final boolean openNpcDropsFromShift(final Player player, final Npc npc) {
		ensureDropIndex();
		final int templateId = npc.getTemplate().getId();
		if (NPC_DROP_CACHE.get(templateId) == null)
			return false;
		player.getQuickVariables().set(QV_NPC_ID, templateId);
		player.getQuickVariables().set(QV_IS_NPC_SPOIL, 0);
		player.getQuickVariables().set(QV_NPC_DROP_PAGE, 1);
		showNpcDropsPage(player, npc.getObjectId());
		return true;
	}

	private static final String getSearchText(final Player player) {
		final String s = player.getQuickVariables().getString(QV_SEARCH_TEXT);
		return s != null ? s : "";
	}

	private static final Category getSearchCategory(final String searchText) {
		if (searchText == null || !searchText.startsWith("category "))
			return null;
		return Category.fromId(searchText.substring("category ".length()).trim());
	}

	private static final String displaySearchText(final String searchText, final Category category) {
		if (category != null)
			return category.label;
		if (searchText == null || searchText.contains("itemlist "))
			return " ";
		return searchText;
	}

	private List<Integer> getCategoryItemIds(final Category category) {
		final List<Integer> items = ITEMS_CACHE.entrySet().stream().filter(e -> isCategoryItem(e.getValue(), category)).map(Entry::getKey).collect(Collectors.toCollection(ArrayList::new));
		if (category == Category.QUEST) {
			for (final int itemId : QUEST_CATEGORY_ITEM_IDS) {
				if (!items.contains(itemId) && getItemTemplate(itemId) != null)
					items.add(itemId);
			}
		}
		items.sort(Comparator.comparing(id -> getItemTemplate(id).getName(), String.CASE_INSENSITIVE_ORDER));
		return items;
	}

	private static final boolean isCategoryItem(final ItemTemplate item, final Category category) {
		final String name = item.getName();
		final String lowerName = name.toLowerCase();
		final Object itemType = item.getItemType();
		return switch (category) {
			case MATERIALS -> itemType == EtcItemType.MATERIAL && !isPartName(lowerName);
			case RECIPES -> itemType == EtcItemType.RECIPE || lowerName.startsWith("recipe:");
			case PARTS -> isPartName(lowerName);
			case ENCHANTS -> itemType == EtcItemType.ENCHT_WP || itemType == EtcItemType.ENCHT_AM || itemType == EtcItemType.GIANT_ENCHT_WP || itemType == EtcItemType.GIANT_ENCHT_AM || itemType == EtcItemType.BLESS_ENCHT_WP || itemType == EtcItemType.BLESS_ENCHT_AM || lowerName.contains("enchant");
			case LIFE_STONES -> lowerName.contains("life stone");
			case ATTRIBUTE -> itemType == EtcItemType.ENCHT_ATTR || itemType == EtcItemType.ENCHT_ATTR_CRYSTAL_ENCHANT_AM || itemType == EtcItemType.ENCHT_ATTR_CRYSTAL_ENCHANT_WP || itemType == EtcItemType.ENCHT_ATTR_ANCIENT_CRYSTAL_ENCHANT_AM || itemType == EtcItemType.ENCHT_ATTR_ANCIENT_CRYSTAL_ENCHANT_WP || lowerName.contains("attribute") || lowerName.contains("fire stone") || lowerName.contains("water stone") || lowerName.contains("earth stone") || lowerName.contains("wind stone") || lowerName.contains("dark stone") || lowerName.contains("holy stone") || lowerName.contains("divine stone");
			case DYES -> itemType == EtcItemType.DYE || lowerName.contains("dye");
			case QUEST -> item.isQuestItem() || isQuestCategoryName(lowerName);
			case AS_GRADE -> item.getCrystalTypePlus() == CrystalType.A || item.getCrystalTypePlus() == CrystalType.S;
		};
	}

	private final ItemTemplate getItemTemplate(final int itemId) {
		final ItemTemplate item = ITEMS_CACHE.get(itemId);
		return item != null ? item : ItemData.getInstance().getTemplate(itemId);
	}

	private static final boolean isQuestCategoryName(final String lowerName) {
		return lowerName.contains("star of destiny") || lowerName.contains("blood oath") || lowerName.contains("blood alliance") || lowerName.contains("ketra") || lowerName.contains("varka") || lowerName.contains("alliance") || lowerName.contains("reagent") || lowerName.contains("moonstone") || lowerName.contains("blood root") || lowerName.contains("volcanic ash") || lowerName.contains("sulfur") || lowerName.contains("lunargent") || lowerName.contains("demonic essence") || lowerName.contains("hellfire oil") || lowerName.contains("ice crystal") || lowerName.contains("divine stone") || lowerName.contains("blooded fabric") || lowerName.contains("red pipette") || lowerName.contains("buffalo") || lowerName.contains("nepenthes") || lowerName.contains("splinter stakato") || lowerName.contains("feather of gabrielle") || lowerName.contains("totem of land dragon");
	}

	private static final boolean isPartName(final String lowerName) {
		return lowerName.contains("part") || lowerName.contains("blade") || lowerName.contains("edge") || lowerName.contains("head") || lowerName.contains("shaft") || lowerName.contains("stem") || lowerName.contains("piece") || lowerName.contains("fragment") || lowerName.contains("lining") || lowerName.contains("stock") || lowerName.contains("pattern") || lowerName.contains("design") || lowerName.contains("fabric") || lowerName.contains("leather");
	}

	private static final String buildCategoryTabs(final Category activeCategory) {
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=680 height=30 cellpadding=0 cellspacing=0 background=\"L2UI_CT1.Windows_DF_TooltipBG\">");
		sb.append("<tr><td height=10></td></tr><tr><td width=7></td>");
		for (final Category category : Category.values()) {
			final boolean active = category == activeCategory;
			sb.append("<td width=74><button action=\"").append(active ? " " : "bypass -h _bbssearchtool;category;" + category.id).append("\" value=\"").append(category.label).append("\" width=74 height=20 fore=\"").append(active ? GREEN_FORE : BROWN_FORE).append("\" back=\"").append(active ? GREEN_BACK : BROWN_BACK).append("\"></td>");
		}
		sb.append("<td width=7></td></tr></table>");
		return sb.toString();
	}

	private static final int clampPage(final int requested, final int totalItems, final int pageSize) {
		final int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / pageSize));
		return Math.min(Math.max(1, requested), totalPages);
	}

	private static final int DROP_ITEM_NAME_MAX_PX = 220;

	private static int charWidthHs9(final char c) {
		if (c == ' ')
			return 3;

		if (c == 'i' || c == 'l' || c == '!' || c == '|' || c == '.' || c == ',' || c == ':')
			return 4;

		if (Character.isUpperCase(c))
			return 7;

		return 6;
	}

	private static String formatDropItemName(final String name) {
		if ((name == null) || name.isEmpty())
			return name;

		int width = 0;
		int cutIndex = name.length();

		for (int i = 0; i < name.length(); i++) {
			width += charWidthHs9(name.charAt(i));

			if (width > DROP_ITEM_NAME_MAX_PX) {
				cutIndex = Math.max(1, i);
				break;
			}
		}

		if (cutIndex >= name.length())
			return name;

		String shortened = name.substring(0, cutIndex).trim();

		if (shortened.endsWith("(") || shortened.endsWith("["))
			shortened = shortened.substring(0, shortened.length() - 1).trim();

		return shortened + "...";
	}

	private static final String formatAmount(final long min, final long max, final double multiplier) {
		final long scaledMin = (long) (multiplier * min);
		final long scaledMax = (long) (multiplier * max);
		return scaledMin == scaledMax ? Long.toString(scaledMin) : scaledMin + "-" + scaledMax;
	}

	private static final String sortDirIcon(final SortDir dir) {
		return switch (dir) {
			case ASC -> "<img src=l2ui_ct1.clan_DF_warlist_arrow1 width=14 height=14>";
			case DESC -> "<img src=l2ui_ct1.clan_DF_warlist_arrow5 width=14 height=14>";
			default -> "";
		};
	}

	private static final String locationButton(final int npcId, final String returnPage) {
		if (findNpcLocation(npcId) == null)
			return "<font name=hs9 color=606060>-</font>";
		return "<button value=\"Location\" action=\"bypass _bbssearchtool;showlocation;" + npcId + ";" + returnPage + "\" width=68 height=18 back=\"L2UI_CT1.Button_DF_Down\" fore=\"L2UI_CT1.Button_DF\">";
	}

	private static final Location findNpcLocation(final int npcId) {
		Npc npc = DBSpawnManager.getInstance().getNpcs().get(npcId);
		if (isValidNpcLocation(npc))
			return new Location(npc);

		npc = GrandBossManager.getInstance().getBoss(npcId);
		if (isValidNpcLocation(npc))
			return new Location(npc);

		final Spawn activeSpawn = SpawnTable.getInstance().getAnySpawn(npcId);
		if (isValidLocation(activeSpawn))
			return new Location(activeSpawn.getX(), activeSpawn.getY(), activeSpawn.getZ());

		final Spawn dbSpawn = DBSpawnManager.getInstance().getSpawns().get(npcId);
		if (isValidLocation(dbSpawn))
			return new Location(dbSpawn.getX(), dbSpawn.getY(), dbSpawn.getZ());

		final StatSet grandBossInfo = GrandBossManager.getInstance().getStatSet(npcId);
		if (grandBossInfo != null) {
			final Location grandBossLocation = new Location(grandBossInfo.getInt("loc_x", 0), grandBossInfo.getInt("loc_y", 0), grandBossInfo.getInt("loc_z", 0));
			if (isValidLocation(grandBossLocation))
				return grandBossLocation;
		}

		final List<Location> locations = new ArrayList<>();
		for (final NpcSpawnTemplate spawn : SpawnData.getInstance().getNpcSpawns(spawnTemplate -> spawnTemplate.getId() == npcId)) {
			final Location location = spawn.getSpawnLocation();
			if (isValidLocation(location))
				locations.add(location);
		}
		return locations.isEmpty() ? null : locations.get(Rnd.get(locations.size()));
	}

	private static final boolean isValidNpcLocation(final Npc npc) {
		return npc != null && !npc.isDead() && isValidLocation(new Location(npc));
	}

	private static final boolean isValidLocation(final Location location) {
		return location != null && (location.getX() != 0 || location.getY() != 0);
	}

	private static final String buildPagination(final String actionWithPagePlaceholder, final int page, final int totalPages, final int containerWidth) {
		if (totalPages <= 1)
			return "";
		String btnCurrent = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_current.html");
		String btnPage = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_page.html");
		String btnPrev = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_prev.html");
		String btnNext = HtmCache.getInstance().getHtm(null, PAGINATION_HTML_DIR + "pagination_button_next.html");
		if (btnCurrent == null || btnPage == null || btnPrev == null || btnNext == null)
			return "";
		btnPage = btnPage.replace(RAIDBOSS_PAGINATION_ACTION, actionWithPagePlaceholder);
		btnPrev = btnPrev.replace(RAIDBOSS_PAGINATION_ACTION, actionWithPagePlaceholder);
		btnNext = btnNext.replace(RAIDBOSS_PAGINATION_ACTION, actionWithPagePlaceholder);
		final StringBuilder sb = new StringBuilder();
		sb.append("<table width=").append(containerWidth).append(" cellpadding=0 cellspacing=0>");
		sb.append("<tr><td align=center><table width=").append(Math.min(totalPages, 10) * 28 + 88).append(">");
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