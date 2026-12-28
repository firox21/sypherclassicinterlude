package handlers.admincommandhandlers;

import java.io.File;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.syphercore.Config;
import org.syphercore.commons.enums.ServerMode;
import org.syphercore.gameserver.cache.HtmCache;
import org.syphercore.gameserver.data.SchemeBufferTable;
import org.syphercore.gameserver.data.sql.CrestTable;
import org.syphercore.gameserver.data.xml.AdminData;
import org.syphercore.gameserver.data.xml.AppearanceItemData;
import org.syphercore.gameserver.data.xml.ArmorSetData;
import org.syphercore.gameserver.data.xml.AttendanceRewardData;
import org.syphercore.gameserver.data.xml.BuyListData;
import org.syphercore.gameserver.data.xml.CombinationItemsData;
import org.syphercore.gameserver.data.xml.DoorData;
import org.syphercore.gameserver.data.xml.EnchantItemData;
import org.syphercore.gameserver.data.xml.EnchantItemGroupsData;
import org.syphercore.gameserver.data.xml.EnchantItemOptionsData;
import org.syphercore.gameserver.data.xml.FakePlayerData;
import org.syphercore.gameserver.data.xml.FishData;
import org.syphercore.gameserver.data.xml.FishingMonstersData;
import org.syphercore.gameserver.data.xml.FishingRodsData;
import org.syphercore.gameserver.data.xml.ItemCrystallizationData;
import org.syphercore.gameserver.data.xml.ItemData;
import org.syphercore.gameserver.data.xml.MultisellData;
import org.syphercore.gameserver.data.xml.NpcData;
import org.syphercore.gameserver.data.xml.NpcNameLocalisationData;
import org.syphercore.gameserver.data.xml.OptionData;
import org.syphercore.gameserver.data.xml.PrimeShopData;
import org.syphercore.gameserver.data.xml.SayuneData;
import org.syphercore.gameserver.data.xml.SendMessageLocalisationData;
import org.syphercore.gameserver.data.xml.SkillData;
import org.syphercore.gameserver.data.xml.TeleporterData;
import org.syphercore.gameserver.data.xml.TransformData;
import org.syphercore.gameserver.data.xml.VariationData;
import org.syphercore.gameserver.data.xml.emerge.ManagerTeleportsData;
import org.syphercore.gameserver.handler.IAdminCommandHandler;
import org.syphercore.gameserver.instancemanager.CursedWeaponsManager;
import org.syphercore.gameserver.instancemanager.FakePlayerChatManager;
import org.syphercore.gameserver.instancemanager.InstanceManager;
import org.syphercore.gameserver.instancemanager.QuestManager;
import org.syphercore.gameserver.instancemanager.WalkingManager;
import org.syphercore.gameserver.instancemanager.ZoneManager;
import org.syphercore.gameserver.model.World;
import org.syphercore.gameserver.model.WorldObject;
import org.syphercore.gameserver.model.actor.Player;
import org.syphercore.gameserver.model.actor.instance.emerge.EmergeManager;
import org.syphercore.gameserver.network.NpcStringId;
import org.syphercore.gameserver.network.SystemMessageId;
import org.syphercore.gameserver.scripting.ScriptEngineManager;
import org.syphercore.gameserver.util.BuilderUtil;
import org.syphercore.gameserver.util.Util;

public class AdminReload implements IAdminCommandHandler {
	private static final Logger LOGGER = Logger.getLogger(AdminReload.class.getName());

	private static final String[] ADMIN_COMMANDS = {
		"admin_reload"
	};

	private static final String RELOAD_USAGE = "Usage: //reload <config|access|npc|quest [quest_id|quest_name]|walker|htm[l] [file|directory]|multisell|buylist|teleport|skill|item|door|effect|handler|enchant|options|fishing|manager>";

	public @Override final boolean useAdminCommand(final String command, final Player activeChar) {
		final StringTokenizer st = new StringTokenizer(command, " ");
		final String actualCommand = st.nextToken();
		if (actualCommand.equalsIgnoreCase("admin_reload")) {
			if (!st.hasMoreTokens()) {
				AdminHtml.showAdminHtml(activeChar, "reload.htm");
				activeChar.sendMessage(RELOAD_USAGE);
				return true;
			}
			final String type = st.nextToken();
			switch (type.toLowerCase()) {
				case "config" -> {
					Config.load(ServerMode.GAME);
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Configs.");
				}
				case "access" -> {
					AdminData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Access.");
				}
				case "npc" -> {
					NpcData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Npcs.");
				}
				case "quest" -> {
					if (st.hasMoreElements()) {
						final String value = st.nextToken();
						if (!Util.isDigit(value)) {
							QuestManager.getInstance().reload(value);
							AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Quest Name:" + value + ".");
						}
						else {
							final int questId = Integer.parseInt(value);
							QuestManager.getInstance().reload(questId);
							AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Quest ID:" + questId + ".");
						}
					}
					else {
						QuestManager.getInstance().reloadAllScripts();
						BuilderUtil.sendSysMessage(activeChar, "All scripts have been reloaded.");
						AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Quests.");
					}
				}
				case "walker" -> {
					WalkingManager.getInstance().load();
					BuilderUtil.sendSysMessage(activeChar, "All walkers have been reloaded");
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Walkers.");
				}
				case "htm", "html" -> {
					if (st.hasMoreElements()) {
						final String path = st.nextToken();
						final File file = new File(Config.DATAPACK_ROOT, "data/html/" + path);
						if (file.exists()) {
							HtmCache.getInstance().reload(file);
							AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Htm File:" + file.getName() + ".");
						}
						else {
							BuilderUtil.sendSysMessage(activeChar, "File or Directory does not exist.");
						}
					}
					else {
						HtmCache.getInstance().reload();
						BuilderUtil.sendSysMessage(activeChar, "Cache[HTML]: " + HtmCache.getInstance().getMemoryUsage() + " megabytes on " + HtmCache.getInstance().getLoadedFiles() + " files loaded");
						AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Htms.");
						for (final WorldObject obj : World.getInstance().getVisibleObjects()) {
							if (obj instanceof final EmergeManager manager)
								manager.setHtmlCachedData();
						}
					}
				}
				case "multisell" -> {
					MultisellData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Multisells.");
				}
				case "buylist" -> {
					BuyListData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Buylists.");
				}
				case "teleport" -> {
					TeleporterData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Teleports.");
				}
				case "skill" -> {
					SkillData.getInstance().reload();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Skills.");
				}
				case "item" -> {
					ItemData.getInstance().reload();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Items.");
				}
				case "door" -> {
					DoorData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Doors.");
				}
				case "zone" -> {
					ZoneManager.getInstance().reload();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Zones.");
				}
				case "cw" -> {
					CursedWeaponsManager.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Cursed Weapons.");
				}
				case "crest" -> {
					CrestTable.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Crests.");
				}
				case "effect" -> {
					try {
						ScriptEngineManager.getInstance().executeScript(ScriptEngineManager.getEffectMasterHandlerFile());
						AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded effect master handler.");
					} catch (final Exception e) {
						LOGGER.log(Level.WARNING, "Failed executing effect master handler!", e);
						BuilderUtil.sendSysMessage(activeChar, "Error reloading effect master handler!");
					}
				}
				case "handler" -> {
					try {
						ScriptEngineManager.getInstance().executeScript(ScriptEngineManager.getMasterHandlerFile());
						AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded master handler.");
					} catch (final Exception e) {
						LOGGER.log(Level.WARNING, "Failed executing master handler!", e);
						BuilderUtil.sendSysMessage(activeChar, "Error reloading master handler!");
					}
				}
				case "enchant" -> {
					EnchantItemOptionsData.getInstance().load();
					EnchantItemGroupsData.getInstance().load();
					EnchantItemData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded item enchanting data.");
				}
				case "transform" -> {
					TransformData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded transform data.");
				}
				case "crystalizable" -> {
					ItemCrystallizationData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded item crystalization data.");
				}
				case "primeshop" -> {
					PrimeShopData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Prime Shop data.");
				}
				case "appearance" -> {
					AppearanceItemData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded appearance item data.");
				}
				case "sayune" -> {
					SayuneData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Sayune data.");
					break;
				}
				case "sets" -> {
					ArmorSetData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Armor sets data.");
				}
				case "options" -> {
					OptionData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Options data.");
				}
				case "fishing" -> {
					FishData.getInstance().load();
					FishingMonstersData.getInstance().load();
					FishingRodsData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Fishing data.");
				}
				case "attendance" -> {
					AttendanceRewardData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Attendance Reward data.");
				}
				case "fakeplayers" -> {
					FakePlayerData.getInstance().load();
					for (final WorldObject obj : World.getInstance().getVisibleObjects()) {
						if (obj.isFakePlayer())
							obj.broadcastInfo();
					}
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Fake Player data.");
				}
				case "fakeplayerchat" -> {
					FakePlayerChatManager.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Fake Player Chat data.");
				}
				case "localisations" -> {
					SystemMessageId.loadLocalisations();
					NpcStringId.loadLocalisations();
					SendMessageLocalisationData.getInstance().load();
					NpcNameLocalisationData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Localisation data.");
				}
				case "instance" -> {
					InstanceManager.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Instances data.");
				}
				case "combination" -> {
					CombinationItemsData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Combination data.");
				}
				case "variation" -> {
					VariationData.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Variation data.");
				}
				case "manager" -> {
					ManagerTeleportsData.getInstance().load();
					SchemeBufferTable.getInstance().load();
					AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Manager NPC data.");
				}
				default -> {
					activeChar.sendMessage(RELOAD_USAGE);
					return true;
				}
			}
			BuilderUtil.sendSysMessage(activeChar, "WARNING: There are several known issues regarding this feature. Reloading server data during runtime is STRONGLY NOT RECOMMENDED for live servers, just for developing environments.");
		}
		return true;
	}

	 public @Override final String[] getAdminCommandList() {
		return ADMIN_COMMANDS;
	}
}