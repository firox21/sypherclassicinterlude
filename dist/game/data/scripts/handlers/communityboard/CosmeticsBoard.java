package handlers.communityboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import org.syphercore.commons.threads.ThreadPool;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.data.xml.PrimeShopData;
import org.syphercore.gameserver.data.xml.TransformData;
import org.syphercore.gameserver.handler.CommunityBoardHandler;
import org.syphercore.gameserver.handler.IParseBoardHandler;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.transform.Transform;
import org.syphercore.gameserver.model.effects.AbstractEffect;
import org.syphercore.gameserver.model.holders.ItemSkillHolder;
import org.syphercore.gameserver.model.item.ItemTemplate;
import org.syphercore.gameserver.model.itemcontainer.Inventory;
import org.syphercore.gameserver.model.primeshop.PrimeShopGroup;
import org.syphercore.gameserver.model.primeshop.PrimeShopItem;
import org.syphercore.gameserver.model.skill.EffectScope;
import org.syphercore.gameserver.model.skill.Skill;
import org.syphercore.gameserver.model.zone.ZoneId;
import org.syphercore.gameserver.network.PacketLogger;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.ExUserInfoCubic;
import org.syphercore.gameserver.network.serverpackets.ExUserInfoEquipSlot;
import org.syphercore.gameserver.network.serverpackets.SetupGauge;
import org.syphercore.gameserver.network.serverpackets.ShopPreviewInfo;
import org.syphercore.gameserver.network.serverpackets.ShowBoard;

import handlers.effecthandlers.SummonAgathion;
import handlers.effecthandlers.Transformation;

public class CosmeticsBoard implements IParseBoardHandler {
	private static final String[] COMMANDS = {
		"_bbscosmetics"
	};

	private static final int PAGE_SIZE = 10;
	private static final int TRY_SECONDS = 5;
	private static final Map<Integer, PreviewSession> PREVIEWS = new ConcurrentHashMap<>();
	private static final class PreviewSession {
		private final CosmeticTryType _type;
		private final int _page;
		private final int _itemId;
		private final int _mountTransformId;
		private final int _agathionNpcId;
		private final Map<Integer, Integer> _equipmentSlots;
		private ScheduledFuture<?> _clearTask;

		private PreviewSession(final CosmeticTryType type, final int page, final int itemId, final int mountTransformId, final int agathionNpcId, final Map<Integer, Integer> equipmentSlots) {
			_type = type;
			_page = page;
			_itemId = itemId;
			_mountTransformId = mountTransformId;
			_agathionNpcId = agathionNpcId;
			_equipmentSlots = equipmentSlots;
		}
	}

	private static final String GREEN_FORE = "L2UI_Emerge.html.SimpleBtnGreen";
	private static final String GREEN_BACK = "L2UI_Emerge.html.SimpleBtnGreen_Down";
	private static final String BROWN_FORE = "L2UI_Emerge.html.SimpleBtnBrown";
	private static final String BROWN_BACK = "L2UI_Emerge.html.SimpleBtnBrown_Down";

	private enum CosmeticTryType {
		ACCESSORY("Accessories"),
		CLOAK("Cloaks"),
		AGATHION("Agathions"),
		SKIN("Skins"),
		MOUNTS("Mounts");

		private final String _label;

		private CosmeticTryType(final String label) {
			_label = label;
		}

		public final String getLabel() {
			return _label;
		}

		public static final CosmeticTryType getDefault() {
			return SKIN;
		}

		public static final CosmeticTryType fromName(final String name, final CosmeticTryType def) {
			if (name == null || name.isEmpty())
				return def;
			try {
				return CosmeticTryType.valueOf(name);
			} catch (final Exception e) {
				return def;
			}
		}
	}

	private static class RemoveWearItemsTask implements Runnable {
		private final Player _player;
		private final PreviewSession _session;

		protected RemoveWearItemsTask(final Player player, final PreviewSession session) {
			_player = player;
			_session = session;
		}

		public @Override void run() {
			try {
				if ((_player == null) || !_player.isOnline())
					return;
				final PreviewSession active = PREVIEWS.remove(_player.getObjectId());
				if (active != _session)
					return;
				restoreAfterTry(_player, _session._type);
					CommunityBoardHandler.separateAndSend(buildHtml(_session._type, _session._page), _player);
				_player.sendPacket(SystemMessageId.YOU_ARE_NO_LONGER_TRYING_ON_EQUIPMENT_2);
			} catch (final Exception e) {
				PacketLogger.warning(getClass().getSimpleName() + ": " + e.getMessage());
			}
		}
	}

	public @Override final String[] getCommunityBoardCommands() {
		return COMMANDS;
	}

	public @Override final boolean parseCommunityBoardCommand(final String command, final Player player) {
		if (player == null)
			return false;
		if (command.startsWith("_bbscosmetics_try;")) {
			final String[] parts = command.split(";");
			final int itemId = parts.length > 1 ? safeInt(parts[1], 0) : 0;
			final CosmeticTryType type = parts.length > 2 ? CosmeticTryType.fromName(parts[2], CosmeticTryType.getDefault()) : CosmeticTryType.getDefault();
			final int page = parts.length > 3 ? safeInt(parts[3], 1) : 1;
			tryCosmetic(player, type, itemId, page);
			player.sendPacket(new ShowBoard());
			return true;
		}
		CosmeticTryType type = CosmeticTryType.getDefault();
		int page = 1;
		if (command.startsWith("_bbscosmetics;")) {
			final String[] parts = command.split(";");
			type = parts.length > 1 ? CosmeticTryType.fromName(parts[1], CosmeticTryType.getDefault()) : CosmeticTryType.getDefault();
			page = parts.length > 2 ? safeInt(parts[2], 1) : 1;
		}
		CommunityBoardHandler.separateAndSend(buildHtml(type, page), player);
		return true;
	}

	private static final int safeInt(final String s, final int def) {
		try {
			return Integer.parseInt(s);
		} catch (final Exception e) {
			return def;
		}
	}

	private static void tryCosmetic(final Player player, final CosmeticTryType type, final int itemId, final int page) {
		if (itemId <= 0)
			return;
		final ItemTemplate tpl = ItemData.getInstance().getTemplate(itemId);
		if (tpl == null) {
			PacketLogger.warning(CosmeticsBoard.class.getSimpleName() + ": Item template not found for cosmetic preview itemId " + itemId);
			return;
		}
		if (type == CosmeticTryType.MOUNTS) {
			if (!isMountItemTemplate(tpl)) {
				player.sendMessage("This item cannot be previewed as a mount.");
				return;
			}
		}
		else if (!tpl.isEquipable())
			return;
		if (!canPreviewCosmetic(player))
			return;

		int mountTransformId = 0;
		int agathionNpcId = 0;
		Map<Integer, Integer> equipmentSlots = null;

		if (type == CosmeticTryType.MOUNTS) {
			if (!canPreviewMount(player))
				return;
			mountTransformId = resolveMountPreviewTransformId(tpl, player);
			if (mountTransformId <= 0) {
				PacketLogger.warning(CosmeticsBoard.class.getSimpleName() + ": No riding mount transform found for item " + itemId);
				player.sendMessage("This mount cannot be previewed right now.");
				return;
			}
			final Transform transform = TransformData.getInstance().getTransform(mountTransformId);
			if ((transform == null) || !transform.isRiding()) {
				PacketLogger.warning(CosmeticsBoard.class.getSimpleName() + ": Transform " + mountTransformId + " for item " + itemId + " is missing or not a riding mount");
				player.sendMessage("This mount cannot be previewed right now.");
				return;
			}
		}
		else if (type == CosmeticTryType.AGATHION) {
			agathionNpcId = resolveAgathionNpcId(tpl);
			if (agathionNpcId <= 0) {
				PacketLogger.warning(CosmeticsBoard.class.getSimpleName() + ": No SummonAgathion npc id found for item " + itemId);
				return;
			}
		}
		else {
			final int previewSlot = switch (Inventory.getPaperdollIndex(tpl.getBodyPart())) {
				case Inventory.PAPERDOLL_BROOCH -> Inventory.PAPERDOLL_CHEST;
				default -> Inventory.getPaperdollIndex(tpl.getBodyPart());
			};
			if (previewSlot < 0) {
				PacketLogger.warning(CosmeticsBoard.class.getSimpleName() + ": Item " + itemId + " has no preview paperdoll slot");
				return;
			}
			equipmentSlots = new HashMap<>();
			equipmentSlots.put(previewSlot, itemId);
		}

		cleanupExistingPreview(player);
		final int previewMs = TRY_SECONDS * 1000;
		final PreviewSession session = new PreviewSession(type, page, itemId, mountTransformId, agathionNpcId, equipmentSlots);
		final boolean useGauge = (type != CosmeticTryType.MOUNTS) && (type != CosmeticTryType.AGATHION);
		if (useGauge)
			player.sendPacket(new SetupGauge(player.getObjectId(), 3, previewMs));
		applyPreviewVisual(player, session);
		session._clearTask = ThreadPool.schedule(new RemoveWearItemsTask(player, session), previewMs);
		PREVIEWS.put(player.getObjectId(), session);
	}
	private static void applyPreviewVisual(final Player player, final PreviewSession session) {
		player.setPreviewItem(true);
		switch (session._type) {
			case MOUNTS -> {
				player.getQuickVariables().set("@previewMount", session._mountTransformId);
				player.updateAbnormalVisualEffects();
			}
			case AGATHION -> {
				player.getQuickVariables().set("@previewAgathion", session._agathionNpcId);
				player.sendPacket(new ExUserInfoCubic(player));
				player.broadcastCharInfo();
			}
			default -> {
				if (session._equipmentSlots != null) {
					player.sendPacket(new ExUserInfoEquipSlot(player));
					player.sendPacket(new ShopPreviewInfo(session._equipmentSlots));
				}
			}
		}
	}

	private static void cleanupExistingPreview(final Player player) {
		final PreviewSession session = PREVIEWS.remove(player.getObjectId());
		if (session == null)
			return;
		if (session._clearTask != null)
			session._clearTask.cancel(false);
		restoreAfterTry(player, session._type);
	}

	private static void restoreAfterTry(final Player player, final CosmeticTryType type) {
		if (player == null || !player.isOnline())
			return;
		player.setPreviewItem(false);
		switch (type) {
			case AGATHION -> {
				player.getQuickVariables().delete("@previewAgathion");
				player.sendPacket(new ExUserInfoCubic(player));
				player.broadcastCharInfo();
			}
			case MOUNTS -> {
				player.getQuickVariables().delete("@previewMount");
				player.updateAbnormalVisualEffects();
			}
			default -> {
				player.broadcastUserInfo();
				player.sendPacket(new ExUserInfoEquipSlot(player));
			}
		}
	}
	private static final String buildHtml(final CosmeticTryType type, int page) {
		final List<PrimeShopGroup> groups = getGroupsForType(type);
		final int totalPages = Math.max(1, (int) Math.ceil(groups.size() / (double) PAGE_SIZE));
		page = Math.max(1, Math.min(page, totalPages));

		final int start = (page - 1) * PAGE_SIZE;
		final int end = Math.min(groups.size(), start + PAGE_SIZE);

		final StringBuilder sb = new StringBuilder(4096);
		sb.append("<html><body><br><center>");

		sb.append("<table width=500 cellpadding=0 cellspacing=0>");
		sb.append("<tr>");
		sb.append("<td width=10></td>");
		sb.append("<td width=32 align=left><img src=\"L2UI_Emerge.html.GearsIcon\" width=32 height=32></td>");
		sb.append("<td width=426 align=left><font name=\"hs9\" color=fbb655>Try Cosmetics</font></td>");
		sb.append("</tr>");
		sb.append("</table>");
		sb.append("<table width=500 cellpadding=0 cellspacing=0>");
		sb.append("<tr>");
		sb.append("<td width=30></td>");
		sb.append("<td width=440 align=left><img src=\"L2UI_Emerge.html.DivideYellow\" width=440 height=1></td>");
		sb.append("<td width=30></td>");
		sb.append("</tr>");
		sb.append("</table>");
		sb.append("<table width=500 cellpadding=0 cellspacing=0><tr><td height=12></td></tr></table>");

		sb.append("<table width=500 cellpadding=0 cellspacing=0 background=L2UI_Emerge.html.Bg1>");
		sb.append("<tr><td height=8></td></tr>");
		sb.append("<tr>");
		for (final CosmeticTryType t : CosmeticTryType.values()) {
			// A kind of cosmetic that the shop does not sell gets no tab.
			if ((t == type) || !getGroupsForType(t).isEmpty())
				sb.append(tabButton(t, type));
		}
		sb.append("</tr>");
		sb.append("</table>");

		sb.append("<table width=500 height=330 cellpadding=0 cellspacing=0 background=L2UI_Emerge.html.BigBg1>");
		sb.append("<tr><td width=500 height=10></td></tr>");
		sb.append("<tr><td width=500>");
		sb.append("<table width=500 cellpadding=2 cellspacing=0>");
		if (groups.isEmpty()) {
			sb.append("<tr><td align=center><font color=\"999999\">No cosmetics found in this category.</font></td></tr>");
		}
		else {
			for (int i = start; i < end; i++) {
				final PrimeShopGroup g = groups.get(i);
				final PrimeShopItem first = g.getItems().isEmpty() ? null : g.getItems().getFirst();
				final int itemId = first != null ? first.getId() : 0;
				final ItemTemplate tpl = ItemData.getInstance().getTemplate(itemId);
				final String name = tpl != null ? tpl.getName() : "Item " + itemId;
				final String icon = tpl != null ? tpl.getIcon() : null;

				sb.append("<tr>");
				sb.append("<td width=52 align=center>");
				if (icon != null && !icon.isEmpty()) {
					sb.append("<img src=\"").append(icon).append("\" width=32 height=32>");
				}
				else {
					sb.append("&nbsp;");
				}
				sb.append("</td>");
				sb.append("<td width=328>");
				sb.append("<font color=\"LEVEL\">").append(escapeHtml(name)).append("</font><br1>");
				sb.append("<font color=\"999999\">Preview duration: ").append(TRY_SECONDS).append("s</font>");
				sb.append("</td>");
				sb.append("<td width=120 align=center>");
				sb.append("<button value=\"Try\" action=\"bypass -h _bbscosmetics_try;").append(itemId).append(";").append(type.name()).append(";").append(page).append("\" width=110 height=28 fore=\"L2UI_Emerge.html.SimpleBtnBrown\" back=\"L2UI_Emerge.html.SimpleBtnBrown_Down\">");
				sb.append("</td>");
				sb.append("</tr>");
			}
		}
		sb.append("</table>");
		sb.append("</td></tr>");
		sb.append("</table>");
		sb.append("<table width=500 cellpadding=0 cellspacing=0><tr><td height=10></td></tr></table>");

		sb.append("<table width=500 cellpadding=2 cellspacing=6><tr>");
		sb.append("<td width=170 align=left>");
		if (page > 1) {
				sb.append("<button value=\"Prev\" action=\"bypass -h _bbscosmetics;").append(type.name()).append(";").append(page - 1).append("\" width=110 height=28 fore=\"L2UI_Emerge.html.SimpleBtnBrown\" back=\"L2UI_Emerge.html.SimpleBtnBrown_Down\">");
		}
		sb.append("</td>");
		sb.append("<td width=160 align=center><font color=\"b8b8b8\">Page ").append(page).append(" / ").append(totalPages).append("</font></td>");
		sb.append("<td width=170 align=right>");
		if (page < totalPages) {
				sb.append("<button value=\"Next\" action=\"bypass -h _bbscosmetics;").append(type.name()).append(";").append(page + 1).append("\" width=110 height=28 fore=\"L2UI_Emerge.html.SimpleBtnBrown\" back=\"L2UI_Emerge.html.SimpleBtnBrown_Down\">");
		}
		sb.append("</td>");
		sb.append("</tr></table>");

		sb.append("<table width=500 cellpadding=0 cellspacing=0><tr><td height=8></td></tr></table>");
		sb.append("<font color=\"999999\">Select a cosmetic to wear it for ").append(TRY_SECONDS).append(" seconds.</font>");

		sb.append("<br><br><button value=\"Back to Home\" action=\"bypass -h _bbshome\" width=220 height=28 fore=\"L2UI_Emerge.html.SimpleBtnBrown\" back=\"L2UI_Emerge.html.SimpleBtnBrown_Down\">");
		sb.append("</center></body></html>");
		return sb.toString();
	}

	private static final String tabButton(final CosmeticTryType tabType, final CosmeticTryType currentType) {
		final boolean active = tabType == currentType;
		final String fore = active ? GREEN_FORE : BROWN_FORE;
		final String back = active ? GREEN_BACK : BROWN_BACK;
		final String action = active ? " " : ("bypass -h _bbscosmetics;" + tabType.name() + ";1");
		final String value = tabType.getLabel();
		return "<td width=100 align=center><button value=\"" + value + "\" action=\"" + action + "\" width=96 height=20 fore=\"" + fore + "\" back=\"" + back + "\"></td>";
	}

	private static final List<PrimeShopGroup> getGroupsForType(final CosmeticTryType type) {
		final List<PrimeShopGroup> out = new ArrayList<>();
		for (final PrimeShopGroup g : PrimeShopData.getInstance().getPrimeItems().values()) {
			if (g == null || g.getItems() == null || g.getItems().isEmpty())
				continue;
			if (!matchesCosmeticTryType(type, g))
				continue;
			out.add(g);
		}
		if ((type == CosmeticTryType.MOUNTS) && out.isEmpty()) {
			PacketLogger.warning(CosmeticsBoard.class.getSimpleName() + ": No mount cosmetics found in PrimeShop. Check mount bracelet items and riding transform skills.");
		}
		Collections.sort(out, Comparator.comparingInt(PrimeShopGroup::getBrId));
		return out;
	}

	private static boolean matchesCosmeticTryType(final CosmeticTryType type, final PrimeShopGroup group) {
		// Goes by the kind of item, so products can move between the tabs of the shop.
		final ItemTemplate tpl = ItemData.getInstance().getTemplate(group.getItems().getFirst().getId());
		if (tpl == null)
			return false;
		final long bodyPart = tpl.getBodyPart();
		return switch (type) {
			case ACCESSORY -> (bodyPart == ItemTemplate.SLOT_HAIR) || (bodyPart == ItemTemplate.SLOT_HAIR2) || (bodyPart == ItemTemplate.SLOT_HAIRALL);
			case CLOAK -> bodyPart == ItemTemplate.SLOT_BACK;
			case AGATHION -> (bodyPart == ItemTemplate.SLOT_L_BRACELET) && !isMountItemTemplate(tpl);
			case SKIN -> isSkinBroochItem(group);
			case MOUNTS -> isMountItemGroup(group);
		};
	}

	private static boolean isMountItemGroup(final PrimeShopGroup group) {
		final PrimeShopItem first = group.getItems().getFirst();
		return isMountItemTemplate(first != null ? ItemData.getInstance().getTemplate(first.getId()) : null);
	}

	private static boolean isMountItemTemplate(final ItemTemplate tpl) {
		if (tpl == null)
			return false;
		if (!hasRidingMountSkill(tpl))
			return false;
		final int paperdollSlot = Inventory.getPaperdollIndex(tpl.getBodyPart());
		return (paperdollSlot == Inventory.PAPERDOLL_RBRACELET) || (paperdollSlot == Inventory.PAPERDOLL_LBRACELET);
	}

	private static boolean hasRidingMountSkill(final ItemTemplate tpl) {
		if (tpl.getAllSkills() == null)
			return false;
		for (final ItemSkillHolder holder : tpl.getAllSkills()) {
			if (TransformData.getInstance().isRidingMountTransformationSkill(holder.getSkill()))
				return true;
		}
		return false;
	}

	private static boolean isSkinBroochItem(final PrimeShopGroup group) {
		final PrimeShopItem first = group.getItems().getFirst();
		final ItemTemplate tpl = first != null ? ItemData.getInstance().getTemplate(first.getId()) : null;
		if (tpl == null)
			return false;
		return Inventory.getPaperdollIndex(tpl.getBodyPart()) == Inventory.PAPERDOLL_BROOCH;
	}

	private static boolean canPreviewCosmetic(final Player player) {
		if (!player.isInsideZone(ZoneId.PEACE)) {
			player.sendMessage("You can only preview cosmetics inside a town.");
			return false;
		}
		return true;
	}

	private static boolean canPreviewMount(final Player player) {
		if (player.isInCombat()) {
			player.sendMessage("You cannot preview a mount while in combat.");
			return false;
		}
		if (player.isSitting()) {
			player.sendMessage("You cannot preview a mount while sitting.");
			return false;
		}
		if (player.isInWater()) {
			player.sendMessage("You cannot preview a mount in water.");
			return false;
		}
		if (player.isMounted() || player.isFlyingMounted()) {
			player.sendMessage("You cannot preview a mount while already riding.");
			return false;
		}
		if (player.isTransformed()) {
			player.sendMessage("You cannot preview a mount while transformed.");
			return false;
		}
		return true;
	}

	private static int resolveAgathionNpcId(final ItemTemplate tpl) {
		if (tpl.getAllSkills() == null)
			return 0;
		for (final ItemSkillHolder holder : tpl.getAllSkills()) {
			final Skill skill = holder.getSkill();
			if (skill == null)
				continue;
			for (final EffectScope scope : EffectScope.values()) {
				final List<AbstractEffect> effects = skill.getEffects(scope);
				if (effects == null)
					continue;
				for (final AbstractEffect effect : effects) {
					final int npcId = extractSummonAgathionNpcId(effect);
					if (npcId > 0)
						return npcId;
				}
			}
		}
		return 0;
	}

	private static int extractSummonAgathionNpcId(final AbstractEffect effect) {
		if (effect == null)
			return 0;
		if (!"SummonAgathion".equals(effect.getClass().getSimpleName()))
			return 0;
		if (effect instanceof SummonAgathion summon)
			return summon.getNpcId();
		try {
			final Object npcId = effect.getClass().getMethod("getNpcId").invoke(effect);
			if (npcId instanceof Integer id)
				return id;
		} catch (final ReflectiveOperationException ignored) {
			// Fall through.
		}
		return 0;
	}

	private static int resolveMountPreviewTransformId(final ItemTemplate tpl, final Player player) {
		if (tpl.getAllSkills() == null)
			return 0;
		for (final ItemSkillHolder holder : tpl.getAllSkills()) {
			final Skill skill = holder.getSkill();
			if (!TransformData.getInstance().isRidingMountTransformationSkill(skill))
				continue;
			for (final EffectScope scope : EffectScope.values()) {
				final List<AbstractEffect> effects = skill.getEffects(scope);
				if (effects == null)
					continue;
				for (final AbstractEffect effect : effects) {
					final int transformId = extractTransformationId(effect, player);
					if (transformId > 0)
						return transformId;
				}
			}
		}
		return 0;
	}

	private static int extractTransformationId(final AbstractEffect effect, final Player player) {
		if (effect instanceof Transformation transformation)
			return pickTransformationIdForAppearance(transformation, player);
		try {
			final Object ids = effect.getClass().getMethod("getTransformationIds").invoke(effect);
			if (ids instanceof List<?> list && !list.isEmpty()) {
				if ((player != null) && (list.size() >= 2) && player.getAppearance().isFemale())
					return (Integer) list.get(1);
				return (Integer) list.get(0);
			}
			final Object first = effect.getClass().getMethod("getFirstTransformationId").invoke(effect);
			if (first instanceof Integer id)
				return id;
		} catch (final ReflectiveOperationException ignored) {
			// Fall through.
		}
		return 0;
	}

	private static int pickTransformationIdForAppearance(final Transformation transformation, final Player player) {
		final List<Integer> ids = transformation.getTransformationIds();
		if (ids == null || ids.isEmpty())
			return 0;
		if ((player != null) && (ids.size() >= 2) && player.getAppearance().isFemale())
			return ids.get(1);
		return ids.get(0);
	}


	private static final String escapeHtml(final String s) {
		if (s == null)
			return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
}
