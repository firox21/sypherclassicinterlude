package org.syphercore.gameserver.model.actor.instance.emerge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.SchemeBufferTable;
import org.syphercore.gameserver.data.xml.ClassListData;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.emerge.ManagerTeleportsData;
import org.syphercore.gameserver.data.xml.emerge.ManagerTeleportsData.ManagerTeleportData;
import org.syphercore.gameserver.enums.ClassId;
import org.syphercore.gameserver.enums.InstanceType;
import org.syphercore.gameserver.enums.Race;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.Summon;
import org.syphercore.gameserver.model.actor.instance.Merchant;
import org.syphercore.gameserver.model.actor.instance.VillageMaster;
import org.syphercore.gameserver.model.actor.templates.NpcTemplate;
import org.syphercore.gameserver.model.holders.BuffSkillHolder;
import org.syphercore.gameserver.model.holders.ClassInfoHolder;
import org.syphercore.gameserver.model.holders.SubClassHolder;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.skill.BuffInfo;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ActionFailed;
import org.syphercore.gameserver.network.serverpackets.ExShowScreenMessage;
import org.syphercore.gameserver.network.serverpackets.MagicSkillUse;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;
import org.syphercore.gameserver.util.Util;

/**
 * @author THEWIZARDLIZ, Dorn
 */
public class EmergeManager extends Merchant {
	private static final Logger LOGGER = Logger.getLogger(EmergeManager.class.getName());
	private static final String HTML_DIR = "data/html/mods/Manager";
	private static final String SUBCLASS_CHANGE_BTN_DF_200 = " width=200 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"";
	private static final String QUICK_VAR_PAGE = "@manager_page";
	private static final String QUICK_VAR_BUFFER = "@manager_buffer";
	private static final String QUICK_VAR_BUFFER_TARGET = "@manager_buffer_target";
	private static final String BUFFER_TARGET_PLAYER = "player";
	private static final String BUFFER_TARGET_SUMMON = "summon";
	private static final String BUFFER_ACTION_TOGGLE_TARGET = "toggleBuffTarget";
	private static final int BUFFER_TARGET_HUD_DURATION_MS = 5000;

	private String htmlSize = "";
	private String header = "";
	private Future<?> saveSchemeTask;

	public EmergeManager(final NpcTemplate template) {
		super(template);
		setInstanceType(InstanceType.Manager);
		setHtmlCachedData();
	}

	@Override
	public boolean isWarehouse() {
		return true;
	}

	public @Override void onSpawn() {
		super.onSpawn();
		SchemeBufferTable.getInstance().saveSchemes();
		saveSchemeTask = ThreadPool.scheduleAtFixedRate(() -> SchemeBufferTable.getInstance().saveSchemes(), TimeUnit.MINUTES.toMillis(1), TimeUnit.MINUTES.toMillis(5));
	}

	public @Override final boolean deleteMe() {
		if (saveSchemeTask != null) {
			saveSchemeTask.cancel(false);
			saveSchemeTask = null;
		}
		return super.deleteMe();
	}

	public @Override final String getHtmlPath(final int npcId, final int value, final Player player) {
		return value == 0 ? String.format("%s/%d.htm", HTML_DIR, npcId) : String.format("%s/%d-%d.htm", HTML_DIR, npcId, value);
	}

	public @Override void onBypassFeedback(final Player player, final String command) {
		if (!Config.ALT_GAME_KARMA_PLAYER_CAN_USE_MANAGER && player.getReputation() < 0) {
			showManagerWindow(player, "manager_pk.htm");
			return;
		}

		final String cmd = command.trim();
		final int sp = cmd.indexOf(' ');
		final String firstToken = sp < 0 ? cmd : cmd.substring(0, sp);
		// Village-style bypass: npc_..._Subclass 1 (first token is "Subclass").
		if (firstToken.equalsIgnoreCase("Subclass")) {
			handleLegacySubclassBypass(player, cmd);
			return;
		}

		final StringTokenizer st = new StringTokenizer(cmd);
		if (!st.hasMoreTokens()) {
			super.onBypassFeedback(player, cmd);
			return;
		}
		String verb = st.nextToken().trim();
		if (verb.startsWith("_")) {
			verb = verb.substring(1).trim();
		}
		final String routeKey = verb.toLowerCase(Locale.ROOT);

		switch (routeKey) {
			case "main", "managershop" -> {
				player.getQuickVariables().set(QUICK_VAR_PAGE, "shop");
				showManagerWindow(player, "manager_shop.htm");
			}
			case "managerbuffer" -> handleBuffer(player, st);
			case "managerservices" -> {
				player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
				showManagerWindow(player, "manager_services.htm");
			}
			case "managersubclass" -> handleManagerSubclass(player, st);
			case "managerteleport" -> {
				player.getQuickVariables().set(QUICK_VAR_PAGE, "teleport");
				handleTeleport(player, st);
			}
			case "managerteleportto" -> {
				player.getQuickVariables().set(QUICK_VAR_PAGE, "teleport");
				handleTeleportTo(player, st);
			}
			default -> super.onBypassFeedback(player, cmd);
		}
	}

	private void handleLegacySubclassBypass(final Player player, final String command) {
		final StringTokenizer t = new StringTokenizer(command.trim());
		if (!t.hasMoreTokens()) {
			return;
		}
		t.nextToken(); // Subclass
		if (!t.hasMoreTokens()) {
			showSubclassAdd(player);
			return;
		}
		try {
			final int op = Integer.parseInt(t.nextToken());
			switch (op) {
				case 1 -> showSubclassAdd(player);
				case 2 -> showSubclassChange(player);
				case 3 -> showSubclassModify(player);
				case 4 -> {
					if (!t.hasMoreTokens()) {
						return;
					}
					doSubclassAdd(player, Integer.parseInt(t.nextToken()));
				}
				case 5 -> {
					if (!t.hasMoreTokens()) {
						return;
					}
					doSubclassChange(player, Integer.parseInt(t.nextToken()));
				}
				case 6 -> {
					if (!t.hasMoreTokens()) {
						return;
					}
					showSubclassModifyPick(player, Integer.parseInt(t.nextToken()));
				}
				case 7 -> {
					if (!t.hasMoreTokens()) {
						return;
					}
					final int slot = Integer.parseInt(t.nextToken());
					if (!t.hasMoreTokens()) {
						return;
					}
					doSubclassModify(player, slot, Integer.parseInt(t.nextToken()));
				}
				default -> showSubclassAdd(player);
			}
		} catch (final NumberFormatException e) {
			LOGGER.warning(EmergeManager.class.getName() + ": Bad subclass bypass: " + command);
		}
	}

	private void handleManagerSubclass(final Player player, final StringTokenizer st) {
		if (!st.hasMoreTokens()) {
			onBypassFeedback(player, "managerServices");
			return;
		}
		switch (st.nextToken()) {
			case "add" -> showSubclassAdd(player);
			case "addDo" -> {
				if (!st.hasMoreTokens()) {
					return;
				}
				final int classId = parseIntOrFail(player, st.nextToken(), "Subclass class id");
				if (classId != -1) {
					doSubclassAdd(player, classId);
				}
			}
			case "change" -> showSubclassChange(player);
			case "changeDo" -> {
				if (!st.hasMoreTokens()) {
					return;
				}
				final int idx = parseIntOrFail(player, st.nextToken(), "Subclass index");
				if (idx != -1) {
					doSubclassChange(player, idx);
				}
			}
			case "modify" -> showSubclassModify(player);
			case "modifyPick" -> {
				if (!st.hasMoreTokens()) {
					return;
				}
				final int slot = parseIntOrFail(player, st.nextToken(), "Subclass slot");
				if (slot != -1) {
					showSubclassModifyPick(player, slot);
				}
			}
			case "modifyDo" -> {
				if (!st.hasMoreTokens()) {
					return;
				}
				final int slot = parseIntOrFail(player, st.nextToken(), "Subclass slot");
				if (slot == -1) {
					return;
				}
				if (!st.hasMoreTokens()) {
					return;
				}
				final int classId = parseIntOrFail(player, st.nextToken(), "New class id");
				if (classId != -1) {
					doSubclassModify(player, slot, classId);
				}
			}
			default -> onBypassFeedback(player, "managerServices");
		}
	}

	private static String escapeButtonLabel(final String label) {
		return label == null ? "" : label.replace("\"", "'");
	}

	private String getSubclassButtonLabel(final ClassId classId) {
		if (classId == null) {
			return "";
		}
		if (!Config.MANAGER_SUBCLASS_BUTTON_USE_SECOND_CLASS_NAME) {
			final ClassInfoHolder info = ClassListData.getInstance().getClass(classId);
			return escapeButtonLabel(info != null ? info.getClassName() : classId.name());
		}
		ClassId walk = classId;
		while ((walk != null) && (walk.level() > 2)) {
			walk = walk.getParent();
		}
		if (walk == null) {
			walk = classId;
		}
		final ClassInfoHolder info = ClassListData.getInstance().getClass(walk);
		return escapeButtonLabel(info != null ? info.getClassName() : walk.name());
	}

	private String getSubclassStoredClassLabel(final ClassId classId) {
		if (classId == null) {
			return "";
		}
		final ClassInfoHolder info = ClassListData.getInstance().getClass(classId);
		return escapeButtonLabel(info != null ? info.getClassName() : classId.name());
	}

	private void sendPlainSubclassHtml(final Player player, final String path) {
		final NpcHtmlMessage html = new NpcHtmlMessage(getObjectId());
		html.setFile(player, path);
		html.replace("%objectId%", String.valueOf(getObjectId()));
		player.sendPacket(html);
	}

	private boolean applySubclassPreconditions(final Player player) {
		if (player.isCastingNow() || player.isAllSkillsDisabled()) {
			player.sendPacket(SystemMessageId.SUBCLASSES_MAY_NOT_BE_CREATED_OR_CHANGED_WHILE_A_SKILL_IS_IN_USE);
			return false;
		}
		if (player.isTransformed()) {
			sendPlainSubclassHtml(player, "data/html/villagemaster/SubClass_NoTransformed.htm");
			return false;
		}
		if (player.hasSummon()) {
			sendPlainSubclassHtml(player, "data/html/villagemaster/SubClass_NoSummon.htm");
			return false;
		}
		if (!player.isInventoryUnder90(true)) {
			player.sendPacket(SystemMessageId.A_SUBCLASS_CANNOT_BE_CREATED_OR_CHANGED_BECAUSE_YOU_HAVE_EXCEEDED_YOUR_INVENTORY_LIMIT);
			return false;
		}
		if (player.getWeightPenalty() >= 2) {
			player.sendPacket(SystemMessageId.A_SUBCLASS_CANNOT_BE_CREATED_OR_CHANGED_WHILE_YOU_ARE_OVER_YOUR_WEIGHT_LIMIT);
			return false;
		}
		return true;
	}

	private void showSubclassAdd(final Player player) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if (player.getTotalSubClasses() >= Config.MAX_SUBCLASS) {
			player.sendMessage("You already have the maximum number of subclasses.");
			return;
		}
		final Set<ClassId> subsAvailable = getAvailableSubClasses(player);
		if (subsAvailable.isEmpty()) {
			if ((player.getRace() == Race.ELF) || (player.getRace() == Race.DARK_ELF)) {
				player.sendMessage("There are no subclass options available for your race at this time.");
			}
			else if (player.getRace() == Race.KAMAEL) {
				player.sendMessage("There are no subclass options available for Kamael at this time.");
			}
			else {
				player.sendMessage("There are no subclasses available at this time.");
			}
			return;
		}

		player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
		final StringBuilder list = new StringBuilder(subsAvailable.size() * 140);
		int col = 0;
		list.append("<tr>");
		for (final ClassId subClass : subsAvailable) {
			final String label = getSubclassButtonLabel(subClass);
			list.append("<td align=center><button value=\"").append(label).append("\" action=\"bypass -h npc_%objectId%_managerSubclass addDo ").append(subClass.getId()).append("\" width=150 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"></td>");
			col++;
			if (col == 2) {
				list.append("</tr><tr>");
				col = 0;
			}
		}
		if (col == 1) {
			list.append("<td></td>");
		}
		list.append("</tr>");
		showManagerWindow(player, "Services/subclass_add.htm", "%list%", list.toString());
	}

	private void showSubclassChange(final Player player) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if ((player.getSubClasses() == null) || player.getSubClasses().isEmpty()) {
			player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
			showManagerWindow(player, "Services/subclass_change_none.htm");
			return;
		}

		player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
		final StringBuilder content2 = new StringBuilder(200);
		final String baseLabel = getSubclassStoredClassLabel(ClassId.getClassId(player.getBaseClass()));
		content2.append("<tr><td align=center><button value=\"").append(baseLabel).append(" (MAIN)").append("\" action=\"bypass -h npc_%objectId%_managerSubclass changeDo 0\"").append(SUBCLASS_CHANGE_BTN_DF_200).append("></td></tr>");

		final List<SubClassHolder> subs = new ArrayList<>(player.getSubClasses().values());
		subs.sort(Comparator.comparingInt(SubClassHolder::getClassIndex));
		for (final SubClassHolder subClass : subs) {
			final String label = getSubclassStoredClassLabel(subClass.getClassDefinition());
			content2.append("<tr><td align=center><button value=\"").append(label).append("\" action=\"bypass -h npc_%objectId%_managerSubclass changeDo ").append(subClass.getClassIndex()).append('"').append(SUBCLASS_CHANGE_BTN_DF_200).append("></td></tr>");
		}

		showManagerWindow(player, "Services/subclass_change.htm", "%list%", content2.toString());
	}

	private void showSubclassModify(final Player player) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if ((player.getSubClasses() == null) || player.getSubClasses().isEmpty()) {
			player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
			showManagerWindow(player, "Services/subclass_modify_none.htm");
			return;
		}

		player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
		final StringBuilder rows = new StringBuilder(220);
		int col = 0;
		int displayIndex = 1;
		rows.append("<tr>");
		for (final Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext(); displayIndex++) {
			final SubClassHolder subClass = subList.next();
			final String label = getSubclassStoredClassLabel(subClass.getClassDefinition());
			rows.append("<td align=center><font color=\"LEVEL\">Sub-class ").append(displayIndex).append("</font><br><button value=\"").append(label).append("\" action=\"bypass -h npc_%objectId%_managerSubclass modifyPick ").append(subClass.getClassIndex()).append("\" width=150 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"></td>");
			col++;
			if (col == 2) {
				rows.append("</tr><tr>");
				col = 0;
			}
		}
		if (col == 1) {
			rows.append("<td></td>");
		}
		rows.append("</tr>");
		showManagerWindow(player, "Services/subclass_modify.htm", "%rows%", rows.toString());
	}

	private void showSubclassModifyPick(final Player player, final int slot) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if ((slot < 1) || (slot > Config.MAX_SUBCLASS)) {
			return;
		}

		final Set<ClassId> subsAvailable = getAvailableSubClasses(player);
		if (subsAvailable.isEmpty()) {
			player.sendMessage("There are no sub classes available at this time.");
			return;
		}

		player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
		final StringBuilder content6 = new StringBuilder(subsAvailable.size() * 140);
		int col = 0;
		content6.append("<tr>");
		for (final ClassId subClass : subsAvailable) {
			final String label = getSubclassButtonLabel(subClass);
			content6.append("<td align=center><button value=\"").append(label).append("\" action=\"bypass -h npc_%objectId%_managerSubclass modifyDo ").append(slot).append(" ").append(subClass.getId()).append("\" width=150 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"></td>");
			col++;
			if (col == 2) {
				content6.append("</tr><tr>");
				col = 0;
			}
		}
		if (col == 1) {
			content6.append("<td></td>");
		}
		content6.append("</tr>");
		showManagerWindow(player, "Services/subclass_modify_pick.htm", "%list%", content6.toString());
	}

	private void doSubclassAdd(final Player player, final int classId) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if (!player.getClient().getFloodProtectors().canChangeSubclass()) {
			LOGGER.warning(EmergeManager.class.getName() + ": " + player + " has performed a subclass change too fast");
			return;
		}

		boolean allowAddition = true;
		if (player.getTotalSubClasses() >= Config.MAX_SUBCLASS) {
			allowAddition = false;
		}
		if (player.getLevel() < 75) {
			allowAddition = false;
		}
		if (allowAddition && !player.getSubClasses().isEmpty()) {
			for (final Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();) {
				final SubClassHolder subClass = subList.next();
				if (subClass.getLevel() < 75) {
					allowAddition = false;
					break;
				}
			}
		}
		if (allowAddition && !Config.ALT_GAME_SUBCLASS_WITHOUT_QUESTS) {
			allowAddition = checkQuests(player);
		}

		if (allowAddition && isValidNewSubClass(player, classId)) {
			if (!player.addSubClass(classId, player.getTotalSubClasses() + 1, false)) {
				player.sendMessage("Unable to add subclass.");
				return;
			}

			player.setActiveClass(player.getTotalSubClasses());

			final SystemMessage msg = new SystemMessage(SystemMessageId.THE_NEW_SUBCLASS_HAS_BEEN_ADDED);
			player.sendPacket(msg);

			player.broadcastUserInfo();

			player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
			showManagerWindow(player, "Services/subclass_add_ok.htm");
		}
		else {
			sendSubclassAddFailedFeedback(player, classId);
		}
	}

	private void sendSubclassAddFailedFeedback(final Player player, final int classId) {
		if (player.getTotalSubClasses() >= Config.MAX_SUBCLASS) {
			player.sendMessage("You already have the maximum number of subclasses.");
			return;
		}
		if (player.getLevel() < 75) {
			player.sendMessage("Your character must be at least level 75 to add a subclass.");
			return;
		}
		for (final Iterator<SubClassHolder> subList = iterSubClasses(player); subList.hasNext();) {
			final SubClassHolder subClass = subList.next();
			if (subClass.getLevel() < 75) {
				player.sendMessage("Every existing subclass must be level 75 or higher before you can add another.");
				return;
			}
		}
		if (!Config.ALT_GAME_SUBCLASS_WITHOUT_QUESTS && !checkQuests(player)) {
			player.sendMessage("You must complete the required subclass quests (or become Noblesse) before adding a subclass.");
			return;
		}
		if (!isValidNewSubClass(player, classId)) {
			player.sendMessage("You cannot add this class as a subclass.");
			return;
		}
		player.sendMessage("Unable to add subclass.");
	}

	private void doSubclassChange(final Player player, final int classIndex) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if (!player.getClient().getFloodProtectors().canChangeSubclass()) {
			LOGGER.warning(EmergeManager.class.getName() + ": " + player + " has performed a subclass change too fast");
			return;
		}

		if (player.getClassIndex() == classIndex) {
			player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
			showManagerWindow(player, "Services/subclass_change_current.htm");
			return;
		}

		player.setActiveClass(classIndex);
		player.sendMessage("You have successfully switched to your subclass.");
		player.broadcastUserInfo();
	}

	private void doSubclassModify(final Player player, final int slot, final int newClassId) {
		if (!applySubclassPreconditions(player)) {
			return;
		}
		if (!player.getClient().getFloodProtectors().canChangeSubclass()) {
			LOGGER.warning(EmergeManager.class.getName() + ": " + player + " has performed a subclass change too fast");
			return;
		}
		if (!isValidNewSubClass(player, newClassId)) {
			return;
		}

		if (player.modifySubClass(slot, newClassId, false)) {
			player.abortCast();
			player.stopAllEffectsExceptThoseThatLastThroughDeath();
			player.stopAllEffects();
			player.stopCubics();
			player.setActiveClass(slot);

			player.getQuickVariables().set(QUICK_VAR_PAGE, "services");
			showManagerWindow(player, "Services/subclass_modify_ok.htm", "%name%", getSubclassStoredClassLabel(ClassId.getClassId(newClassId)));

			final SystemMessage msg = new SystemMessage(SystemMessageId.THE_NEW_SUBCLASS_HAS_BEEN_ADDED);
			player.sendPacket(msg);
		}
		else {
			player.setActiveClass(0);
			player.sendMessage("The sub class could not be added, you have been reverted to your base class.");
		}
	}

	private boolean checkQuests(final Player player) {
		// Noble players can add Sub-Classes without quests
		if (player.isNoble()) {
			return true;
		}

		QuestState qs = player.getQuestState("Q00234_FatesWhisper");
		if ((qs == null) || !qs.isCompleted()) {
			return false;
		}

		qs = player.getQuestState("Q00235_MimirsElixir");
		if ((qs == null) || !qs.isCompleted()) {
			return false;
		}

		return true;
	}

	private static Iterator<SubClassHolder> iterSubClasses(final Player player) {
		return player.getSubClasses().values().iterator();
	}

	private Set<ClassId> getAvailableSubClasses(final Player player) {
		final Set<ClassId> validSubclasses = EnumSet.noneOf(ClassId.class);
		for (final ClassId subClass : VillageMaster.getMainSubclassSet()) {
			if (Config.MANAGER_SUBCLASS_INTERLUDE_ONLY) {
				final Race r = subClass.getRace();
				if ((r != Race.HUMAN) && (r != Race.ELF) && (r != Race.DARK_ELF) && (r != Race.ORC) && (r != Race.DWARF)) {
					continue;
				}
			}
			if (Config.MANAGER_SUBCLASS_EXCLUDE_KAMAEL && (subClass.getRace() == Race.KAMAEL)) {
				continue;
			}
			if (isValidNewSubClass(player, subClass.getId())) {
				validSubclasses.add(subClass);
			}
		}
		return validSubclasses;
	}

	private final boolean isValidNewSubClass(final Player player, final int classId) {
		final ClassId cid = ClassId.getClassId(classId);
		if (cid == null) {
			return false;
		}

		// Base (main) class must drive restrictions, not the currently active class.
		final ClassId baseCid = ClassId.getClassId(player.getBaseClass());
		final ClassId baseSecondCid = (baseCid != null && baseCid.level() > 2) ? baseCid.getParent() : baseCid;

		// Interlude retail restriction: Elf and Dark Elf subclasses can't be mixed.
		if (((player.getRace() == Race.ELF) && (cid.getRace() == Race.DARK_ELF)) || ((player.getRace() == Race.DARK_ELF) && (cid.getRace() == Race.ELF))) {
			return false;
		}

		// Can't sub same class line (compare against base class line).
		if (baseCid != null && (baseCid.equalsOrChildOf(cid) || cid.equalsOrChildOf(baseCid))) {
			return false;
		}

		// Can't duplicate existing subclasses
		for (final SubClassHolder sub : player.getSubClasses().values()) {
			if (sub.getClassId() == classId) {
				return false;
			}
		}

		final var subclassMap = VillageMaster.getSubclassSetMap();
		// Restriction map: some classes can't mix (evaluate against 2nd occupation of the base class).
		final Set<ClassId> set = baseSecondCid != null ? subclassMap.get(baseSecondCid) : null;
		if (set != null && set.contains(cid)) {
			return false;
		}

		for (final SubClassHolder sub : player.getSubClasses().values()) {
			final Set<ClassId> subSet = subclassMap.get(sub.getClassDefinition());
			if (subSet != null && subSet.contains(cid)) {
				return false;
			}
		}

		// Kamael restriction (mirrors VillageMaster menu rule)
		if (!Config.ALT_GAME_SUBCLASS_EVERYWHERE && (player.getRace() == Race.KAMAEL) && (cid.getRace() != Race.KAMAEL)) {
			return false;
		}

		return true;
	}

	public @Override void showChatWindow(final Player player, final int value) {
		if (!Config.ALT_GAME_KARMA_PLAYER_CAN_USE_MANAGER && player.getReputation() < 0) {
			showManagerWindow(player, "manager_pk.htm");
			return;
		}

		if (value == 0) {
			onBypassFeedback(player, "main");
			return;
		}

		super.showChatWindow(player, value);
	}

	public @Override void showChatWindow(final Player player, final String filename) {
		onBypassFeedback(player, filename);
	}

	private void handleBuffer(final Player player, final StringTokenizer st) {
		player.getQuickVariables().set(QUICK_VAR_PAGE, "buffer");

		final String bufferHeader = HtmCache.getInstance().getHtm(null, HTML_DIR + "/Buffer/buffer_header.htm");
		if (!st.hasMoreTokens()) {
			player.getQuickVariables().set(QUICK_VAR_BUFFER, "main");
			showBufferWindow(player, "manager_buffer.htm", bufferHeader);
			return;
		}

		switch (st.nextToken()) {
			case BUFFER_ACTION_TOGGLE_TARGET -> {
				handleBufferTargetToggle(player, bufferHeader);
				return;
			}
			case "page" -> {
				handleBufferPage(player, st, bufferHeader);
				return;
			}
			case "buff" -> {
				handleBufferBuff(player, st, bufferHeader);
				return;
			}
			case "schemes" -> {
				player.getQuickVariables().set(QUICK_VAR_BUFFER, "schemes");
				handleBufferSchemes(player, st, bufferHeader);
				return;
			}
			case "preset" -> {
				handleBufferPreset(player, st);
				showBufferWindow(player, "manager_buffer.htm", bufferHeader);
				return;
			}
			case "restore" -> {
				player.setCurrentHpMp(player.getMaxHp(), player.getMaxMp());
				player.setCurrentCp(player.getMaxCp());
			}
			case "cancel" -> player.stopAllEffectsExceptThoseThatLastThroughDeath();
		}

		showBufferWindow(player, "manager_buffer.htm", bufferHeader);
	}

	private void handleBufferPage(final Player player, final StringTokenizer st, final String bufferHeader) {
		final String subList = st.hasMoreTokens() ? st.nextToken() : "";
		if (subList.isEmpty()) {
			sendDebugAndFail(player, "Buffer sublist is null or empty");
			return;
		}

		final String pageName = subList.replace("Buffer/", "");
		player.getQuickVariables().set(QUICK_VAR_BUFFER, pageName);

		final String subListHtm = String.format("%s/%s.htm", HTML_DIR, subList);
		if (HtmCache.getInstance().getHtm(player, subListHtm) == null) {
			sendDebugAndFail(player, "Missing HTML " + subListHtm);
			return;
		}

		final String processedBufferHeader = processBufferHeader(player, bufferHeader);
		showManagerWindow(player, subListHtm.replace(HTML_DIR + "/", ""), "%bufferHeader%", processedBufferHeader);
	}

	private void handleBufferBuff(final Player player, final StringTokenizer st, final String bufferHeader) {
		if (!st.hasMoreTokens()) {
			sendDebugAndFail(player, "Buff ID is missing");
			handleBuffer(player, new StringTokenizer(""));
			return;
		}

		final int buffId = parseIntOrFail(player, st.nextToken(), "Invalid buff ID");
		if (buffId == -1)
			return;

		final BuffSkillHolder holder = SchemeBufferTable.getInstance().getAvailableBuff(buffId);
		if (holder == null) {
			sendDebugAndFail(player, "Buff ID not available: " + buffId);
			return;
		}
		final boolean hasVip = Config.VIP_SYSTEM_ENABLED && (player.getVipTier() > 0) && (player.getVipTierExpiration() > System.currentTimeMillis());
		if ("Bonus Buffs".equalsIgnoreCase(holder.getType()) && !player.hasPremiumStatus() && !hasVip) {
			player.sendPacket(new SystemMessage(SystemMessageId.S1_2).addString("VIP/Premium status required."));
			if (st.hasMoreTokens())
				handleBufferPage(player, st, bufferHeader);
			return;
		}

		applyBufferEffects(player, holder);

		if (st.hasMoreTokens())
			handleBufferPage(player, st, bufferHeader);
	}

	private void handleBufferSchemes(final Player player, final StringTokenizer st, final String bufferHeader) {
		final SchemeBufferTable table = SchemeBufferTable.getInstance();
		final String processedBufferHeader = processBufferHeader(player, bufferHeader);
		if (!st.hasMoreTokens()) {
			showSchemesListWindow(player, table, processedBufferHeader);
			return;
		}
		switch (st.nextToken()) {
			case "create" -> handleSchemeCreate(player, st, table, processedBufferHeader);
			case "doScheme" -> handleSchemeApply(player, st, table);
			case "edit" -> handleSchemeEdit(player, st, table, processedBufferHeader);
			case "delete" -> handleSchemeDelete(player, st, table, processedBufferHeader);
		}
	}

	private void showSchemesListWindow(final Player player, final SchemeBufferTable table, final String bufferHeader) {
		final Map<String, List<Integer>> schemes = table.getPlayerSchemes(player.getObjectId());
		final StringBuilder schemesList = new StringBuilder();
		if (schemes == null || schemes.isEmpty()) {
			final String empty = HtmCache.getInstance().getHtm(null, HTML_DIR + "/Buffer/scheme_template_empty.htm");
			schemesList.append(empty);
		}
		else {
			final String template = HtmCache.getInstance().getHtm(null, HTML_DIR + "/Buffer/scheme_template.htm");
			if (template == null) {
				sendDebugAndFail(player, "Missing HTML " + HTML_DIR + "/Buffer/scheme_template.htm");
				return;
			}
			for (final String name : schemes.keySet())
				schemesList.append(template.replace("%name%", name));
		}
		showManagerWindow(player, "Buffer/schemes.htm", "%maxSchemes%", Config.BUFFER_MAX_SCHEMES, "%mySchemes%", schemesList.toString(), "%bufferHeader%", bufferHeader);
	}

	private void handleSchemeCreate(final Player player, final StringTokenizer st, final SchemeBufferTable table, final String bufferHeader) {
		if (!st.hasMoreTokens()) {
			sendDebugAndFail(player, "Scheme name is missing");
			showSchemesListWindow(player, table, bufferHeader);
			return;
		}
		final String schemeName = st.nextToken();
		if (schemeName.length() > 14) {
			player.sendMessage("Scheme name is too long. Maximum length is 14 characters.");
			showSchemesListWindow(player, table, bufferHeader);
			return;
		}
		final String sanitized = schemeName.replace(" ", "").replace(".", "").replace(",", "").replace("-", "").replace("+", "").replace("!", "").replace("?", "");
		if (!Util.isAlphaNumeric(sanitized)) {
			player.sendMessage("Please use plain alphanumeric characters.");
			showSchemesListWindow(player, table, bufferHeader);
			return;
		}
		final Map<String, List<Integer>> schemes = table.getPlayerSchemes(player.getObjectId());
		if (schemes != null) {
			if (schemes.size() >= Config.BUFFER_MAX_SCHEMES) {
				player.sendMessage("Maximum schemes amount is already reached.");
				showSchemesListWindow(player, table, bufferHeader);
				return;
			}
			if (schemes.containsKey(schemeName)) {
				player.sendMessage("The scheme name already exists.");
				showSchemesListWindow(player, table, bufferHeader);
				return;
			}
		}
		try {
			final List<Integer> buffIds = new ArrayList<>();
			for (final BuffInfo buff : player.getEffectList().getEffects()) {
				if (table.getAvailableBuff(buff.getSkill().getId()) != null)
					buffIds.add(buff.getSkill().getId());
			}
			table.setScheme(player.getObjectId(), schemeName.trim(), buffIds);
			player.sendMessage("Buff scheme saved. " + schemeName);
		} catch (final Exception e) {
			sendDebugAndFail(player, "Error saving scheme: " + e.getMessage());
		}
		showSchemesListWindow(player, table, bufferHeader);
	}

	private void handleSchemeEdit(final Player player, final StringTokenizer st, final SchemeBufferTable table, final String bufferHeader) {
		if (!st.hasMoreTokens()) {
			sendDebugAndFail(player, "Scheme name is missing");
			showSchemesListWindow(player, table, bufferHeader);
			return;
		}
		final String schemeName = st.nextToken();
		final Map<String, List<Integer>> schemes = table.getPlayerSchemes(player.getObjectId());
		if ((schemes == null) || !schemes.containsKey(schemeName)) {
			player.sendMessage("Scheme not found: " + schemeName);
			showSchemesListWindow(player, table, bufferHeader);
			return;
		}
		try {
			final List<Integer> buffIds = new ArrayList<>();
			for (final BuffInfo buff : player.getEffectList().getEffects()) {
				if (table.getAvailableBuff(buff.getSkill().getId()) != null) {
					buffIds.add(buff.getSkill().getId());
				}
			}
			table.setScheme(player.getObjectId(), schemeName.trim(), buffIds);
			player.sendMessage("Buff scheme updated. " + schemeName);
		} catch (final Exception e) {
			sendDebugAndFail(player, "Error updating scheme: " + e.getMessage());
		}
		showSchemesListWindow(player, table, bufferHeader);
	}

	private void handleSchemeDelete(final Player player, final StringTokenizer st, final SchemeBufferTable table, final String bufferHeader) {
		if (!st.hasMoreTokens()) {
			sendDebugAndFail(player, "Scheme name is missing");
			showSchemesListWindow(player, table, bufferHeader);
			return;
		}
		final String schemeName = st.nextToken();
		if (table.deleteScheme(player.getObjectId(), schemeName.trim())) {
			player.sendMessage("Scheme deleted. " + schemeName);
		}
		else {
			player.sendMessage("Scheme not found: " + schemeName);
		}
		showSchemesListWindow(player, table, bufferHeader);
	}

	private void handleSchemeApply(final Player player, final StringTokenizer st, final SchemeBufferTable table) {
		final String schemeName = st.nextToken();
		for (final int skillId : table.getScheme(player.getObjectId(), schemeName)) {
			final BuffSkillHolder holder = table.getAvailableBuff(skillId);
			if (holder == null)
				continue;
			applyBufferEffects(player, holder);
		}
		onBypassFeedback(player, "managerBuffer schemes");
	}

	private void handleBufferPreset(final Player player, final StringTokenizer st) {
		if (!st.hasMoreTokens()) {
			sendDebugAndFail(player, "Preset ID is missing");
			return;
		}
		final int presetId = parseIntOrFail(player, st.nextToken(), "Invalid preset ID");
		if (presetId == -1)
			return;
		final SchemeBufferTable table = SchemeBufferTable.getInstance();
		final List<Integer> presetSkills = table.getPreset(presetId);
		if (presetSkills.isEmpty()) {
			sendDebugAndFail(player, "Preset ID " + presetId + " not found or empty");
			return;
		}
		for (final int skillId : presetSkills) {
			final BuffSkillHolder holder = table.getAvailableBuff(skillId);
			if (holder == null)
				continue;
			applyBufferEffects(player, holder);
		}
	}

	private void handleBufferTargetToggle(final Player player, final String bufferHeader) {
		if (isBufferTargetSummon(player)) {
			setBufferTargetPlayer(player);
		}
		else if (getValidBufferSummon(player) == null) {
			player.sendPacket(new SystemMessage(SystemMessageId.S1_2).addString("You must summon your pet first before receiving summon buffs."));
			showCurrentBufferPage(player, bufferHeader);
			return;
		}
		else {
			setBufferTargetSummon(player);
		}

		sendBufferTargetHudMessage(player);
		showCurrentBufferPage(player, bufferHeader);
	}

	private void applyBufferEffects(final Player player, final BuffSkillHolder holder) {
		final Creature target = resolveBufferTarget(player);
		final Skill skill = SkillData.getInstance().getSkill(holder.getId(), holder.getLevel());
		if (skill == null)
			return;

		final int abnormalTime = holder.getBufferAbnormalTime();
		if (abnormalTime > 0)
			skill.applyEffects(this, target, false, false, true, abnormalTime, null);
		else
			skill.applyEffects(this, target);

		player.sendPacket(new MagicSkillUse(this, target, holder.getId(), holder.getLevel(), 300, 0));
	}

	private Creature resolveBufferTarget(final Player player) {
		if (!isBufferTargetSummon(player))
			return player;

		final Summon summon = getValidBufferSummon(player);
		if (summon == null) {
			setBufferTargetPlayer(player);
			return player;
		}
		return summon;
	}

	private Summon getValidBufferSummon(final Player player) {
		if (!player.hasSummon())
			return null;

		final Summon pet = player.getPet();
		if (isValidBufferSummon(player, pet))
			return pet;

		for (final Summon servitor : player.getServitors().values()) {
			if (isValidBufferSummon(player, servitor))
				return servitor;
		}
		return null;
	}

	private boolean isValidBufferSummon(final Player player, final Summon summon) {
		return (summon != null) && summon.isSpawned() && !summon.isDead() && (summon.getOwner() == player);
	}

	private boolean isBufferTargetSummon(final Player player) {
		return BUFFER_TARGET_SUMMON.equals(player.getQuickVariables().getString(QUICK_VAR_BUFFER_TARGET));
	}

	private void setBufferTargetPlayer(final Player player) {
		player.getQuickVariables().set(QUICK_VAR_BUFFER_TARGET, BUFFER_TARGET_PLAYER);
	}

	private void setBufferTargetSummon(final Player player) {
		player.getQuickVariables().set(QUICK_VAR_BUFFER_TARGET, BUFFER_TARGET_SUMMON);
	}

	private void sendBufferTargetHudMessage(final Player player) {
		final Creature target = resolveBufferTarget(player);
		final String targetName = (target == player) ? "Player" : "Summon";
		player.sendPacket(new ExShowScreenMessage("Target for buffs: " + targetName, ExShowScreenMessage.TOP_CENTER, BUFFER_TARGET_HUD_DURATION_MS));
	}

	private void showCurrentBufferPage(final Player player, final String bufferHeader) {
		final String currentBufferPage = player.getQuickVariables().getString(QUICK_VAR_BUFFER);
		final String processedBufferHeader = processBufferHeader(player, bufferHeader);

		if ((currentBufferPage == null) || "main".equals(currentBufferPage)) {
			showBufferWindow(player, "manager_buffer.htm", bufferHeader);
			return;
		}

		if ("schemes".equals(currentBufferPage)) {
			showSchemesListWindow(player, SchemeBufferTable.getInstance(), processedBufferHeader);
			return;
		}

		showManagerWindow(player, "Buffer/" + currentBufferPage + ".htm", "%bufferHeader%", processedBufferHeader);
	}

	private void handleTeleport(final Player player, final StringTokenizer st) {
		if (!st.hasMoreTokens()) {
			showManagerWindow(player, "manager_teleport.htm");
			return;
		}
		final String subListHtm = String.format("%s/%s.htm", HTML_DIR, st.nextToken());
		if (HtmCache.getInstance().getHtm(player, subListHtm) == null) {
			sendDebugAndFail(player, "Missing HTML " + subListHtm);
			return;
		}
		showManagerWindow(player, subListHtm.replace(HTML_DIR + "/", ""));
	}

	private void handleTeleportTo(final Player player, final StringTokenizer st) {
		if (!st.hasMoreTokens()) {
			sendDebugAndFail(player, "Teleport ID is missing");
			return;
		}
		final int teleportId = parseIntOrFail(player, st.nextToken(), "Invalid teleport ID");
		if (teleportId == -1)
			return;
		final ManagerTeleportData teleport = ManagerTeleportsData.getInstance().getTeleportById(teleportId);
		if (teleport == null) {
			sendDebugAndFail(player, "Teleport ID not found: " + teleportId);
			return;
		}
		final int x = teleport.loc().getX();
		final int y = teleport.loc().getY();
		final int z = teleport.loc().getZ();
		if (x == 0 && y == 0 && z == 0) {
			sendDebugAndFail(player, "Teleport ID " + teleportId + " has invalid coordinates");
			return;
		}
		if (teleport.priceId() > 0 && teleport.price() > 0) {
			if (player.getInventory().getInventoryItemCount(teleport.priceId(), -1) < teleport.price()) {
				player.sendMessage("You do not have enough items.");
				return;
			}
			if (!player.destroyItemByItemId("ManagerTeleport", teleport.priceId(), teleport.price(), this, true))
				return;
		}
		player.teleToLocation(x, y, z);
	}

	private void showBufferWindow(final Player player, final String htmlFile, final String bufferHeader) {
		final String processedBufferHeader = processBufferHeader(player, bufferHeader);
		showManagerWindow(player, htmlFile, "%bufferHeader%", processedBufferHeader);
	}

	private final String processBufferHeader(final Player player, final String bufferHeader) {
		final String currentBufferPage = player.getQuickVariables().getString(QUICK_VAR_BUFFER);

		final String buffsButton = currentBufferPage != null && currentBufferPage.startsWith("buffs") ? "L2UI_Emerge.Button_DF_Green" : "L2UI_ct1.button_df";
		final String mainButton = "main".equals(currentBufferPage) ? "L2UI_Emerge.Button_DF_Green" : "L2UI_ct1.button_df";
		final String schemesButton = "schemes".equals(currentBufferPage) ? "L2UI_Emerge.Button_DF_Green" : "L2UI_ct1.button_df";
		final String songsButton = "songs".equals(currentBufferPage) ? "L2UI_Emerge.Button_DF_Green" : "L2UI_ct1.button_df";
		final String dancesButton = "dances".equals(currentBufferPage) ? "L2UI_Emerge.Button_DF_Green" : "L2UI_ct1.button_df";
		final String propheciesButton = "prophecies".equals(currentBufferPage) ? "L2UI_Emerge.Button_DF_Green" : "L2UI_ct1.button_df";

		final String buffsBypass = currentBufferPage != null && currentBufferPage.startsWith("buffs") ? " " : "bypass -h npc_%objectId%_managerBuffer page Buffer/buffs_1";
		final String mainBypass = "main".equals(currentBufferPage) ? " " : "bypass -h npc_%objectId%_managerBuffer";
		final String schemesBypass = "schemes".equals(currentBufferPage) ? " " : "bypass -h npc_%objectId%_managerBuffer schemes";
		final String songsBypass = "songs".equals(currentBufferPage) ? " " : "bypass -h npc_%objectId%_managerBuffer page Buffer/songs";
		final String dancesBypass = "dances".equals(currentBufferPage) ? " " : "bypass -h npc_%objectId%_managerBuffer page Buffer/dances";
		final String propheciesBypass = "prophecies".equals(currentBufferPage) ? " " : "bypass -h npc_%objectId%_managerBuffer page Buffer/prophecies";

		return bufferHeader.replace("%activeBuffs%", buffsButton).replace("%activeMain%", mainButton).replace("%activeSchemes%", schemesButton).replace("%activeSongs%", songsButton).replace("%activeDances%", dancesButton).replace("%activeProphecies%", propheciesButton).replace("%bypassBuffs%", buffsBypass).replace("%bypassMain%", mainBypass).replace("%bypassSchemes%", schemesBypass).replace("%bypassSongs%", songsBypass).replace("%bypassDances%", dancesBypass).replace("%bypassProphecies%", propheciesBypass);
	}

	private void showManagerWindow(final Player player, final String htmlFile, final Object... replacements) {
		if (htmlSize.isEmpty() || header.isEmpty())
			setHtmlCachedData();

		final String currentPage = player.getQuickVariables().getString(QUICK_VAR_PAGE);

		final String shopButton = "shop".equals(currentPage) ? "L2UI_Emerge.Tab_Shop_Selected" : "L2UI_Emerge.Tab_Shop_Unselected";
		final String bufferButton = "buffer".equals(currentPage) ? "L2UI_Emerge.Tab_Buffer_Selected" : "L2UI_Emerge.Tab_Buffer_Unselected";
		final String servicesButton = "services".equals(currentPage) ? "L2UI_Emerge.Tab_Services_Selected" : "L2UI_Emerge.Tab_Services_Unselected";
		final String teleportButton = "teleport".equals(currentPage) ? "L2UI_Emerge.Tab_Teleport_Selected" : "L2UI_Emerge.Tab_Teleport_Unselected";

		final String shopBypass = "shop".equals(currentPage) ? " " : "bypass -h npc_%objectId%_managerShop";
		final String bufferBypass = "buffer".equals(currentPage) ? " " : "bypass -h npc_%objectId%_managerBuffer";
		final String servicesBypass = "services".equals(currentPage) ? " " : "bypass -h npc_%objectId%_managerServices";
		final String teleportBypass = "teleport".equals(currentPage) ? " " : "bypass -h npc_%objectId%_managerTeleport";

		final Object[] defaults = {
			"%defaultSize%",
			htmlSize,
			"%header%",
			header,
			"%activeShop%",
			shopButton,
			"%activeBuffer%",
			bufferButton,
			"%activeServices%",
			servicesButton,
			"%activeTeleport%",
			teleportButton,
			"%bypassShop%",
			shopBypass,
			"%bypassBuffer%",
			bufferBypass,
			"%bypassServices%",
			servicesBypass,
			"%bypassTeleport%",
			teleportBypass
		};

		final Object[] merged = new Object[defaults.length + replacements.length];
		System.arraycopy(defaults, 0, merged, 0, defaults.length);
		System.arraycopy(replacements, 0, merged, defaults.length, replacements.length);

		showChatWindowReplace(player, HTML_DIR + "/" + htmlFile, merged);
	}

	public void setHtmlCachedData() {
		htmlSize = HtmCache.getInstance().getHtm(null, HTML_DIR + "/manager_defaultSize.htm");
		header = HtmCache.getInstance().getHtm(null, HTML_DIR + "/manager_header.htm");
	}

	private static void sendDebugAndFail(final Player player, final String message) {
		player.sendPacket(ActionFailed.STATIC_PACKET);
		if (player.isGM())
			player.sendDebug(message);
	}

	private static final int parseIntOrFail(final Player player, final String value, final String debugPrefix) {
		try {
			return Integer.parseInt(value);
		} catch (final NumberFormatException e) {
			sendDebugAndFail(player, debugPrefix + ": " + value);
			return -1;
		}
	}
}