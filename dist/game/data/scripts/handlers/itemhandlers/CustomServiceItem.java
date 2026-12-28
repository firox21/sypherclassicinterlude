package handlers.itemhandlers;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.syphercore.commons.util.Rnd;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.xml.ClassListData;
import org.syphercore.gameserver.handler.IItemHandler;
import org.syphercore.gameserver.model.holders.ClassInfoHolder;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.model.actor.Playable;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.holders.SubClassHolder;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.model.quest.Quest;
import org.syphercore.gameserver.model.quest.QuestState;
import org.syphercore.gameserver.model.quest.State;
import org.syphercore.gameserver.network.serverpackets.ExVoteSystemInfo;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * @author Dorn
 */
public class CustomServiceItem implements IItemHandler {
	private static final String MANAGER_BTN_DF_200 = " width=200 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\"";

	private static final String SUB_SWAP_AWAIT_RELOG_VAR = "SUB_SWAP_AWAIT_RELOG";
	/** Matches {@code PlayerVariables.SEX_CHANGE_AWAIT_RELOG} — inlined so scripts compile against older cores. */
	private static final String SEX_CHANGE_AWAIT_RELOG_VAR = "SEX_CHANGE_AWAIT_RELOG";
	private static final String SUB_SWAP_NOTICE_HTM = "data/html/item/55011_subswap_notice.htm";
	private static final String CHANGE_SEX_NOTICE_HTM = "data/html/item/55002_changesex_notice.htm";

	private static final Method SWAP_MAIN_WITH_SUBCLASS_SLOT;
	static {
		Method m = null;
		try {
			m = Player.class.getMethod("swapMainWithSubclassSlot", int.class);
		} catch (final NoSuchMethodException ignored) {
		}
		SWAP_MAIN_WITH_SUBCLASS_SLOT = m;
	}

	public static boolean trySwapMainWithSubclass(final Player player, final int classIndex) {
		if (SWAP_MAIN_WITH_SUBCLASS_SLOT == null) {
			player.sendMessage("Subclass swap needs an updated GameServer.jar from this SypherCore tree.");
			return false;
		}
		try {
			final Object r = SWAP_MAIN_WITH_SUBCLASS_SLOT.invoke(player, classIndex);
			return (r instanceof Boolean) ? ((Boolean) r).booleanValue() : false;
		} catch (final ReflectiveOperationException e) {
			return false;
		}
	}

	public static void applySubSwapFreezeAndRelogNotice(final Player player) {
		player.getVariables().set(SUB_SWAP_AWAIT_RELOG_VAR, "1");
		player.getVariables().storeMe();
		player.setBlockActions(true);
		player.broadcastUserInfo();
		String html = HtmCache.getInstance().getHtm(player, SUB_SWAP_NOTICE_HTM);
		if (html == null) {
			//@formatter:off
			html = "<html whdw=450 wndh=460><body><center><font color=\"LEVEL\">Main / subclass swap</font></center><br><br>"
				+ "Main and subclass were swapped. <font color=\"LEVEL\">Log out and log in</font>. No movement or skills until then. Chat works.<br><br>"
				+ "<font color=\"999999\">Escape - Log Out</font></body></html>";
			//@formatter:on
		}
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, SUB_TO_MAIN_CLASS);
		msg.setHtml(html);
		player.sendPacket(msg);
	}

	public static void applyChangeSexFreezeAndRelogNotice(final Player player) {
		player.getVariables().set(SEX_CHANGE_AWAIT_RELOG_VAR, "1");
		player.getVariables().storeMe();
		player.setBlockActions(true);
		player.broadcastUserInfo();
		String html = HtmCache.getInstance().getHtm(player, CHANGE_SEX_NOTICE_HTM);
		if (html == null) {
			//@formatter:off
			html = "<html whdw=450 wndh=460><body><center><font color=\"LEVEL\">Change sex</font></center><br><br>"
				+ "Your sex was changed. <font color=\"LEVEL\">Log out and log in</font> to refresh your character. No movement or skills until then. Chat works.<br><br>"
				+ "<font color=\"999999\">Escape - Log Out</font></body></html>";
			//@formatter:on
		}
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, CHANGE_SEX);
		msg.setHtml(html);
		player.sendPacket(msg);
	}

	public static void sendSubMainSwapFailureHint(final Player player, final int classIndex) {
		if (player.hasSummon()) {
			player.sendMessage("Dismiss your pet or servitor before swapping main and subclass.");
		} else if (player.isTransformed()) {
			player.sendMessage("You cannot swap while transformed.");
		} else if (player.isSubclassLocked()) {
			player.sendMessage("Another subclass operation is in progress. Try again shortly.");
		} else if (player.isSubClassActive()) {
			player.sendMessage("Switch to your main class, then try again.");
		} else {
			final SubClassHolder sub = player.getSubClasses().get(classIndex);
			if (sub == null) {
				player.sendMessage("Invalid subclass slot.");
			} else if (sub.isDualClass()) {
				player.sendMessage("Dual class slots cannot be swapped with your main class.");
			} else {
				player.sendMessage("Could not swap. Try again or contact a GM if this persists.");
			}
		}
	}

	private static boolean hasSwappableSubclass(final Player player) {
		for (final SubClassHolder s : player.getSubClasses().values()) {
			if (!s.isDualClass()) {
				return true;
			}
		}
		return false;
	}

	private static String escapeButtonLabel(final String label) {
		return label == null ? "" : label.replace("\"", "'");
	}

	private static String subclassSwapSlotLabel(final SubClassHolder sub) {
		final ClassInfoHolder info = ClassListData.getInstance().getClass(sub.getClassId());
		final String name = (info != null) ? info.getClassName() : ("ID " + sub.getClassId());
		return escapeButtonLabel("Slot " + sub.getClassIndex() + ": " + name);
	}

	private static boolean validateSubMainSwapItemUse(final Player player) {
		if (player.isSubClassActive()) {
			player.sendMessage("Switch to your main class, then use this item.");
			return false;
		}
		if (player.getSubClasses().isEmpty()) {
			player.sendMessage("You need at least one subclass.");
			return false;
		}
		if (!hasSwappableSubclass(player)) {
			player.sendMessage("No subclass can be swapped (dual class slots cannot be swapped with main).");
			return false;
		}
		if (player.hasSummon()) {
			player.sendMessage("Dismiss your pet or servitor before using this scroll.");
			return false;
		}
		if (player.isTransformed()) {
			player.sendMessage("You cannot use this scroll while transformed.");
			return false;
		}
		return true;
	}

	private static final int MAX_MALE_HAIR_STYLE = 4;

	public static final int CHANGE_SEX = 55002;
	public static final int RECOMMENDATIONS_200 = 55003;
	public static final int CHANGE_ALLIANCE_NAME = 55004;
	public static final int CHANGE_CLAN_NAME = 55005;
	public static final int CHANGE_PET_NAME = 55006;
	public static final int CHANGE_CHARACTER_NAME = 55007;
	public static final int SUB_CLASS_QUEST = 55008;
	public static final int NOBLESSE_QUEST = 55009;
	public static final int REMOVE_PK_SCROLL = 55010;
	public static final int SUB_TO_MAIN_CLASS = 55011;
	public static final int CHANGE_CLAN_LEADER = 55012;

	@Override
	public boolean useItem(final Playable playable, final Item item, final boolean forceUse) {
		final Player player = playable.asPlayer();
		if (player == null) {
			return false;
		}

		switch (item.getId()) {
			case CHANGE_SEX:
				return useChangeSex(player, item);
			case RECOMMENDATIONS_200:
				return useRecommendations(player, item);
			case CHANGE_ALLIANCE_NAME:
				return showAllianceNameHelp(player, item);
			case CHANGE_CLAN_NAME:
				return showClanNameHelp(player, item);
			case CHANGE_PET_NAME:
				return showPetRenameHtml(player, item);
			case CHANGE_CHARACTER_NAME:
				return showCharRenameHtml(player, item);
			case SUB_CLASS_QUEST:
				return useSubclassQuestComplete(player, item);
			case NOBLESSE_QUEST:
				return useNoblesseBarakielStart(player, item);
			case REMOVE_PK_SCROLL:
				return useRemovePkScroll(player, item);
			case SUB_TO_MAIN_CLASS:
				return useSubMainSwap(player, item);
			case CHANGE_CLAN_LEADER:
				return showClanLeaderHelp(player, item);
			default:
				return false;
		}
	}

	private static boolean useChangeSex(final Player player, final Item item) {
		if (player.getRace() == org.syphercore.gameserver.enums.Race.ERTHEIA) {
			player.sendMessage("Ertheia characters cannot change sex with this item.");
			return false;
		}
		if (player.getAppearance().isFemale()) {
			player.getAppearance().setMale();
			// Male characters have fewer hair styles than female ones.
			if (player.getAppearance().getHairStyle() > MAX_MALE_HAIR_STYLE) {
				player.getAppearance().setHairStyle(0);
			}
		} else {
			player.getAppearance().setFemale();
		}
		player.destroyItem("ChangeSex", item, 1, player, true);
		player.storeMe();
		player.broadcastUserInfo();
		applyChangeSexFreezeAndRelogNotice(player);
		return true;
	}

	private static boolean useRecommendations(final Player player, final Item item) {
		if (player.getRecomHave() >= 255) {
			player.sendMessage("You already have the maximum of 255 recommendations.");
			return false;
		}
		final int next = Math.min(255, player.getRecomHave() + 200);
		player.setRecomHave(next);
		player.storeRecommendations();
		player.destroyItem("Rec200", item, 1, player, true);
		player.sendPacket(new ExVoteSystemInfo(player));
		player.broadcastUserInfo();
		player.sendMessage("You received 200 recommendations (capped at 255).");
		return true;
	}

	private static boolean isAllianceLeader(final Player player) {
		if (!player.isClanLeader() || (player.getClan() == null)) {
			return false;
		}
		return player.getClan().getId() == player.getClan().getAllyId();
	}

	private static boolean showAllianceNameHelp(final Player player, final Item item) {
		if (!isAllianceLeader(player)) {
			player.sendMessage("Only the alliance leader (leader of the founding clan) can change the alliance name.");
			return false;
		}
		String html = HtmCache.getInstance().getHtm(player, "data/html/item/55004.htm");
		if (html == null) {
			//@formatter:off
			html = "<html><body><center><font color=LEVEL>Change Alliance Name</font></center><br>"
				+ "You are the alliance leader. Changing the alliance name is normally done through the Alliance Master NPC / pledge menus "
				+ "(or your server’s web tools). This window only verifies leader status."
				+ "</body></html>";
			//@formatter:on
		}
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, CHANGE_ALLIANCE_NAME);
		msg.setHtml(html);
		msg.replace("%objectId%", String.valueOf(item.getObjectId()));
		player.sendPacket(msg);
		player.destroyItem("AllianceNameHelp", item, 1, player, true);
		return true;
	}

	private static boolean showClanNameHelp(final Player player, final Item item) {
		if (!player.isClanLeader()) {
			player.sendMessage("You must be clan leader to use this item.");
			return false;
		}
		String html = HtmCache.getInstance().getHtm(player, "data/html/item/55005.htm");
		if (html == null) {
			//@formatter:off
			html = "<html><body><center><font color=LEVEL>Change Clan Name</font></center><br>"
				+ "As clan leader, use the Village Master or your server’s clan rename service. This item only displays instructions."
				+ "</body></html>";
			//@formatter:on
		}
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, CHANGE_CLAN_NAME);
		msg.setHtml(html);
		msg.replace("%objectId%", String.valueOf(item.getObjectId()));
		player.sendPacket(msg);
		player.destroyItem("ClanNameHelp", item, 1, player, true);
		return true;
	}

	private static boolean showPetRenameHtml(final Player player, final Item item) {
		//@formatter:off
		final String html = "<html whdw=450 wndh=460><body><center>"
			+ "<table width=250 cellpadding=2 cellspacing=0><tr><td align=center><font color=\"LEVEL\">Rename pet</font></td></tr></table><br>"
			+ "Summon your pet, type a new name, then confirm.<br><br>"
			+ "<edit var=\"pet_name\" width=200><br><br>"
			+ "<table width=250 cellpadding=2 cellspacing=2>"
			+ "<tr><td align=center>"
			+ "<button value=\"Confirm\" action=\"bypass -h PremiumService pet_rename " + item.getObjectId() + " $pet_name\" width=185 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\">"
			+ "</td></tr></table>"
			+ "</center></body></html>";
		//@formatter:on
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, CHANGE_PET_NAME);
		msg.setHtml(html);
		player.sendPacket(msg);
		return true;
	}

	private static boolean showCharRenameHtml(final Player player, final Item item) {
		//@formatter:off
		final String html = "<html whdw=450 wndh=460><body><center>"
			+ "<table width=250 cellpadding=2 cellspacing=0><tr><td align=center><font color=\"LEVEL\">Change character name</font></td></tr></table><br>"
			+ "You may use this once every 30 days. Alphanumeric name only.<br><br>"
			+ "<edit var=\"new_name\" width=200><br><br>"
			+ "<table width=250 cellpadding=2 cellspacing=2>"
			+ "<tr><td align=center>"
			+ "<button value=\"Confirm\" action=\"bypass -h PremiumService char_rename " + item.getObjectId() + " $new_name\" width=185 height=24 back=\"L2UI_ct1.button_df\" fore=\"L2UI_ct1.button_df\">"
			+ "</td></tr></table>"
			+ "</center></body></html>";
		//@formatter:on
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, CHANGE_CHARACTER_NAME);
		msg.setHtml(html);
		player.sendPacket(msg);
		return true;
	}

	private static final int Q_FATES_WHISPER = 234;
	private static final int Q_MIMIRS_ELIXIR = 235;
	private static final int MIN_LEVEL_SUBCLASS_QUEST = 75;
	private static final int MIN_LEVEL_NOBLESSE_QUEST = 75;

	private static boolean useSubclassQuestComplete(final Player player, final Item item)
	{
		if (player.getLevel() < MIN_LEVEL_SUBCLASS_QUEST)
		{
			player.sendMessage("You must be at least level " + MIN_LEVEL_SUBCLASS_QUEST + " to use this item.");
			return false;
		}

		final Quest q234 = QuestManager.getInstance().getQuest(Q_FATES_WHISPER);
		final Quest q235 = QuestManager.getInstance().getQuest(Q_MIMIRS_ELIXIR);
		if ((q234 == null) || (q235 == null))
		{
			player.sendMessage("Subclass prerequisite quests are not loaded on this server.");
			return false;
		}

		final QuestState st234 = q234.getQuestState(player, true);
		final QuestState st235 = q235.getQuestState(player, true);
		if (st234.isCompleted() && st235.isCompleted())
		{
			player.sendMessage("You have already completed the subclass prerequisite quests.");
			return false;
		}

		if (!st234.isCompleted())
		{
			q234.removeRegisteredQuestItems(player);
			st234.setState(State.COMPLETED);
		}
		if (!st235.isCompleted())
		{
			q235.removeRegisteredQuestItems(player);
			st235.setState(State.COMPLETED);
		}

		player.destroyItem("SubclassQuest", item, 1, player, true);
		player.sendMessage("Subclass prerequisite quests (234 & 235) are marked completed. You may now add a subclass.");
		return true;
	}

	private static boolean useNoblesseBarakielStart(final Player player, final Item item)
	{
		if (player.getLevel() < MIN_LEVEL_NOBLESSE_QUEST)
		{
			player.sendMessage("You must be at least level " + MIN_LEVEL_NOBLESSE_QUEST + " to use this item.");
			return false;
		}
		if (player.isNoble())
		{
			player.sendMessage("You are already Noblesse.");
			return false;
		}
		final Quest q = QuestManager.getInstance().getQuest(246);
		if (q == null) {
			player.sendMessage("Quest 246 is not loaded on this server.");
			return false;
		}
		QuestState st = player.getQuestState(q.getName());
		if ((st != null) && st.isCompleted()) {
			player.sendMessage("You have already completed this Noblesse quest chain.");
			return false;
		}
		if ((st != null) && (st.getCond() >= 4)) {
			player.sendMessage("You have already reached the Barakiel step of the Noblesse quest.");
			return false;
		}
		st = q.getQuestState(player, true);
		st.setState(State.STARTED);
		st.setCond(4, true);
		player.destroyItem("NoblesseShortcut", item, 1, player, true);
		player.sendMessage("Your Noblesse path is set to the Barakiel step — defeat Barakiel for Rain Song.");
		return true;
	}

	private static boolean useRemovePkScroll(final Player player, final Item item) {
		final int pk = player.getPkKills();
		if (pk <= 0) {
			player.sendMessage("You have no PK count to remove.");
			return false;
		}
		final int remove = Math.min(pk, Rnd.get(1, 5));
		player.setPkKills(pk - remove);
		player.destroyItem("RemovePk", item, 1, player, true);
		player.storeMe();
		player.broadcastUserInfo();
		player.sendMessage("Removed " + remove + " PK (random 1–5, not more than your current PK).");
		return true;
	}

	private static boolean useSubMainSwap(final Player player, final Item item) {
		if (!validateSubMainSwapItemUse(player)) {
			return false;
		}
		if (player.getSubClasses().size() == 1) {
			final int onlyIndex = player.getSubClasses().keySet().iterator().next();
			if (trySwapMainWithSubclass(player, onlyIndex)) {
				player.destroyItem("SubMainSwap", item, 1, player, true);
				applySubSwapFreezeAndRelogNotice(player);
				return true;
			}
			sendSubMainSwapFailureHint(player, onlyIndex);
			return false;
		}
		final StringBuilder sb = new StringBuilder(512);
		sb.append("<html whdw=450 wndh=460><body><center>");
		sb.append("<table width=280 cellpadding=2 cellspacing=0><tr><td align=center><font color=\"LEVEL\">Swap main with subclass</font></td></tr></table><br>");
		sb.append("<font color=\"FFCC66\">Choose which subclass slot to swap with your main class:</font><br><br>");
		boolean builtChoice = false;
		final List<Integer> indices = new ArrayList<>(player.getSubClasses().keySet());
		indices.sort(Comparator.naturalOrder());
		sb.append("<table width=280 cellpadding=2 cellspacing=2>");
		for (final int idx : indices) {
			final SubClassHolder sub = player.getSubClasses().get(idx);
			if ((sub == null) || sub.isDualClass()) {
				continue;
			}
			builtChoice = true;
			sb.append("<tr><td align=center><button value=\"").append(subclassSwapSlotLabel(sub)).append("\" action=\"bypass -h PremiumService swapsub ").append(item.getObjectId()).append(' ').append(idx).append('"').append(MANAGER_BTN_DF_200).append("></td></tr>");
		}
		sb.append("</table>");
		sb.append("</center></body></html>");
		if (!builtChoice) {
			player.sendMessage("No subclass slot available to swap.");
			return false;
		}
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, SUB_TO_MAIN_CLASS);
		msg.setHtml(sb.toString());
		player.sendPacket(msg);
		return true;
	}

	private static boolean showClanLeaderHelp(final Player player, final Item item) {
		if (!player.isClanLeader()) {
			player.sendMessage("You must be clan leader to transfer leadership.");
			return false;
		}
		//@formatter:off
		final String html = "<html><body><center><font color=LEVEL>Transfer clan leader</font></center><br>"
			+ "Target must be online, in your clan, and not an academy member.<br><br>"
			+ "<edit var=\"leader_name\" width=150><br><br>"
			+ "<button value=\"Transfer\" action=\"bypass -h PremiumService clan_leader " + item.getObjectId() + " $leader_name\" width=100 height=21 back=\"L2UI_CH3.bigbutton2_down\" fore=\"L2UI_CH3.bigbutton2\">"
			+ "</body></html>";
		//@formatter:on
		final NpcHtmlMessage msg = new NpcHtmlMessage(0, CHANGE_CLAN_LEADER);
		msg.setHtml(html);
		player.sendPacket(msg);
		return true;
	}
}
