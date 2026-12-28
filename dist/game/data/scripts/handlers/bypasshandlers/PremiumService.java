package handlers.bypasshandlers;

import org.syphercore.Config;
import org.syphercore.gameserver.data.sql.CharInfoTable;
import org.syphercore.gameserver.data.sql.PetNameTable;
import org.syphercore.gameserver.data.xml.FakePlayerData;
import org.syphercore.gameserver.instancemanager.CharacterPremiumPointsManager;
import org.syphercore.gameserver.handler.IBypassHandler;
import org.syphercore.gameserver.model.Party;
import org.syphercore.gameserver.model.actor.Creature;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.Pet;
import org.syphercore.gameserver.model.clan.Clan;
import org.syphercore.gameserver.model.clan.ClanMember;
import org.syphercore.gameserver.model.item.instance.Item;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.network.serverpackets.NpcHtmlMessage;
import org.syphercore.gameserver.network.serverpackets.PartySmallWindowAll;
import org.syphercore.gameserver.network.serverpackets.PartySmallWindowDeleteAll;
import org.syphercore.gameserver.network.serverpackets.SystemMessage;
import org.syphercore.gameserver.util.Util;

import handlers.itemhandlers.CustomServiceItem;

/**
 * @author Dorn
 */
public class PremiumService implements IBypassHandler {
	/** Matches {@code PlayerVariables.PREMIUM_LAST_CHAR_RENAME} — inlined so scripts compile against older cores. */
	private static final String PREMIUM_LAST_CHAR_RENAME_VAR = "PREMIUM_LAST_CHAR_RENAME";

	private static final long RENAME_COOLDOWN_MS = 30L * 24 * 60 * 60 * 1000;

	private static final String[] COMMANDS = {
		"PremiumService"
	};

	private static boolean isForbiddenName(final String name) {
		for (final String forbidden : Config.FORBIDDEN_NAMES) {
			if (!forbidden.isEmpty() && name.toLowerCase().contains(forbidden.toLowerCase())) {
				return true;
			}
		}
		return false;
	}

	private static String escapeItemHtml(final String text) {
		if (text == null) {
			return "";
		}
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	public static void showPremiumItemSuccessHtml(final Player player, final int itemTemplateId, final String sectionTitle, final String innerHtml) {
		final String html = "<html whdw=450 wndh=460><body><center>"
			+ "<table width=250 cellpadding=2 cellspacing=0><tr><td align=center><font color=\"LEVEL\">" + escapeItemHtml(sectionTitle) + "</font></td></tr></table><br>"
			+ innerHtml
			+ "<br><br><font color=\"999999\">Close this window.</font>"
			+ "</center></body></html>";
		player.sendPacket(new NpcHtmlMessage(0, itemTemplateId, html));
	}

	@Override
	public boolean useBypass(String command, Player player, Creature bypassOrigin) {
		final String[] parts = command.split(" ", 4);
		if (parts.length < 3) {
			return false;
		}
		final String action = parts[1];
		final int itemObjectId;
		try {
			itemObjectId = Integer.parseInt(parts[2]);
		} catch (final NumberFormatException ignored) {
			return false;
		}

		switch (action) {
			case "char_rename": {
				if (parts.length < 4) {
					return false;
				}
				final String newName = parts[3].trim();
				if ((newName.length() < 1) || (newName.length() > 16)) {
					player.sendMessage("Invalid name length.");
					return false;
				}
				if (!Util.isAlphaNumeric(newName)) {
					player.sendMessage("Name must only contain alphanumeric characters.");
					return false;
				}
				if (!Config.CHARNAME_TEMPLATE_PATTERN.matcher(newName).matches() || isForbiddenName(newName) || (FakePlayerData.getInstance().getProperName(newName) != null)) {
					player.sendMessage("That name is not allowed.");
					return false;
				}
				if (!player.validateItemManipulation(itemObjectId, "premium_char_rename")) {
					return false;
				}
				final Item ticket = player.getInventory().getItemByObjectId(itemObjectId);
				if ((ticket == null) || (ticket.getId() != CustomServiceItem.CHANGE_CHARACTER_NAME)) {
					return false;
				}
				final long last = player.getVariables().getLong(PREMIUM_LAST_CHAR_RENAME_VAR, 0);
				if ((last != 0) && ((System.currentTimeMillis() - last) < RENAME_COOLDOWN_MS)) {
					player.sendMessage("You can use this item only once every 30 days.");
					return false;
				}
				if (CharInfoTable.getInstance().doesCharNameExist(newName)) {
					player.sendMessage("That name is already taken.");
					return false;
				}
				player.destroyItem("PremiumRename", ticket, 1, player, true);
				player.setName(newName);
				CharInfoTable.getInstance().addName(player);
				player.getVariables().set(PREMIUM_LAST_CHAR_RENAME_VAR, String.valueOf(System.currentTimeMillis()));
				player.getVariables().storeMe();
				player.storeMe();
				CharacterPremiumPointsManager.getInstance().syncWalletIdentity(player.getObjectId(), player.getAccountName(), player.getName());
				player.sendMessage("Your name has been changed.");
				player.broadcastUserInfo();
				if (player.isInParty()) {
					final Party party = player.getParty();
					party.broadcastToPartyMembers(player, PartySmallWindowDeleteAll.STATIC_PACKET);
					for (Player member : party.getMembers()) {
						if (member != player) {
							member.sendPacket(new PartySmallWindowAll(member, party));
						}
					}
				}
				final Clan clan = player.getClan();
				if (clan != null) {
					clan.broadcastClanStatus();
				}
				showPremiumItemSuccessHtml(player, CustomServiceItem.CHANGE_CHARACTER_NAME, "Change character name",
					"<font color=\"LEVEL\">Success.</font><br><br>Your new name is <font color=\"LEVEL\">" + escapeItemHtml(newName) + "</font>.");
				return true;
			}
			case "pet_rename": {
				if (parts.length < 4) {
					return false;
				}
				final String petName = parts[3].trim();
				if ((petName.length() < 1) || (petName.length() > 16)) {
					player.sendMessage("Pet name length must be 1–16 characters.");
					return false;
				}
				if (!player.validateItemManipulation(itemObjectId, "premium_pet_rename")) {
					return false;
				}
				final Item scroll = player.getInventory().getItemByObjectId(itemObjectId);
				if ((scroll == null) || (scroll.getId() != CustomServiceItem.CHANGE_PET_NAME)) {
					return false;
				}
				final Pet pet = player.getPet();
				if (pet == null) {
					player.sendMessage("Summon your pet (wolf, hatchling, strider, etc.) before using this.");
					return false;
				}
				if (!PetNameTable.getInstance().isValidPetName(petName)) {
					player.sendPacket(SystemMessageId.AN_INVALID_CHARACTER_IS_INCLUDED_IN_THE_PET_S_NAME);
					return false;
				}
				if (PetNameTable.getInstance().doesPetNameExist(petName, pet.getTemplate().getId())) {
					player.sendPacket(SystemMessageId.THIS_IS_ALREADY_IN_USE_BY_ANOTHER_PET);
					return false;
				}
				player.destroyItem("PremiumPetRename", scroll, 1, player, true);
				pet.setName(petName);
				pet.storeMe();
				player.sendMessage("Your pet name has been updated.");
				pet.broadcastInfo();
				showPremiumItemSuccessHtml(player, CustomServiceItem.CHANGE_PET_NAME, "Rename pet",
					"<font color=\"LEVEL\">Success.</font><br><br>Your pet is now named <font color=\"LEVEL\">" + escapeItemHtml(petName) + "</font>.");
				return true;
			}
			case "clan_leader": {
				if (parts.length < 4) {
					return false;
				}
				final String memberName = parts[3].trim();
				if (!player.validateItemManipulation(itemObjectId, "premium_clan_leader")) {
					return false;
				}
				final Item scroll = player.getInventory().getItemByObjectId(itemObjectId);
				if ((scroll == null) || (scroll.getId() != CustomServiceItem.CHANGE_CLAN_LEADER)) {
					return false;
				}
				if (!player.isClanLeader()) {
					player.sendPacket(SystemMessageId.YOU_ARE_NOT_AUTHORIZED_TO_DO_THAT);
					return false;
				}
				if (player.getName().equalsIgnoreCase(memberName)) {
					return false;
				}
				final Clan clan = player.getClan();
				final ClanMember member = clan.getClanMember(memberName);
				if (member == null) {
					final SystemMessage sm = new SystemMessage(SystemMessageId.S1_DOES_NOT_EXIST);
					sm.addString(memberName);
					player.sendPacket(sm);
					return false;
				}
				if (!member.isOnline()) {
					player.sendPacket(SystemMessageId.THAT_PLAYER_IS_NOT_CURRENTLY_ONLINE);
					return false;
				}
				if (member.getPlayer().isAcademyMember()) {
					player.sendPacket(SystemMessageId.THAT_PRIVILEGE_CANNOT_BE_GRANTED_TO_A_CLAN_ACADEMY_MEMBER);
					return false;
				}
				player.destroyItem("PremiumClanLeader", scroll, 1, player, true);
				final boolean leaderChangePending = clan.getNewLeaderId() != 0;
				if (Config.ALT_CLAN_LEADER_INSTANT_ACTIVATION) {
					clan.setNewLeader(member);
					showPremiumItemSuccessHtml(player, CustomServiceItem.CHANGE_CLAN_LEADER, "Transfer clan leader",
						"<font color=\"LEVEL\">Success.</font><br><br><font color=\"LEVEL\">" + escapeItemHtml(memberName) + "</font> is now clan leader.");
				} else if (!leaderChangePending) {
					clan.setNewLeaderId(member.getObjectId(), true);
					showPremiumItemSuccessHtml(player, CustomServiceItem.CHANGE_CLAN_LEADER, "Transfer clan leader",
						"<font color=\"LEVEL\">Success.</font><br><br>Leadership transfer to <font color=\"LEVEL\">" + escapeItemHtml(memberName) + "</font> has been registered.");
					final NpcHtmlMessage msg = new NpcHtmlMessage(0);
					msg.setFile(player, "data/scripts/village_master/ClanMaster/9000-07-success.htm");
					player.sendPacket(msg);
				} else {
					showPremiumItemSuccessHtml(player, CustomServiceItem.CHANGE_CLAN_LEADER, "Transfer clan leader",
						"<font color=\"LEVEL\">Notice.</font><br><br>A clan leadership change is already in progress.");
					final NpcHtmlMessage msg = new NpcHtmlMessage(0);
					msg.setFile(player, "data/scripts/village_master/ClanMaster/9000-07-in-progress.htm");
					player.sendPacket(msg);
				}
				return true;
			}
			case "swapsub": {
				if (parts.length < 4) {
					return false;
				}
				final int slot;
				try {
					slot = Integer.parseInt(parts[3].trim());
				} catch (final NumberFormatException ignored) {
					return false;
				}
				if (!player.validateItemManipulation(itemObjectId, "premium_swapsub")) {
					return false;
				}
				final Item swapScroll = player.getInventory().getItemByObjectId(itemObjectId);
				if ((swapScroll == null) || (swapScroll.getId() != CustomServiceItem.SUB_TO_MAIN_CLASS)) {
					return false;
				}
				if (CustomServiceItem.trySwapMainWithSubclass(player, slot)) {
					player.destroyItem("PremiumSubMainSwap", swapScroll, 1, player, true);
					CustomServiceItem.applySubSwapFreezeAndRelogNotice(player);
					return true;
				}
				CustomServiceItem.sendSubMainSwapFailureHint(player, slot);
				return false;
			}
			default:
				return false;
		}
	}

	@Override
	public String[] getBypassList() {
		return COMMANDS;
	}
}
